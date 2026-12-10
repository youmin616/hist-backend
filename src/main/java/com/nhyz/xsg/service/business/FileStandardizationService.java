package com.nhyz.xsg.service.business;

import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SysFileMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;

/**
 * 史料文件标准化服务。
 *
 * <p>资料入库时统一物理文件名、图片格式和尺寸，并记录 SHA-256；视频和文档采用格式准入， 不在没有转码能力时伪装成转换成功。原始文件名始终保留在
 * sys_file.original_name。
 */
@Service
@RequiredArgsConstructor
public class FileStandardizationService {

    private static final int MAX_IMAGE_SIDE = 1920;
    private static final Set<String> IMAGE_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "bmp", "gif", "tif", "tiff");

    private final SysFileMapper fileMapper;
    private final CloudStorageService cloudStorageService;

    @Value("${xsg.upload-dir}")
    private String uploadDir;

    /** 保存资料前先校验附件，避免不符合标准的文件形成有效资料记录。 */
    public void validate(Long fileId, String category) {
        if (fileId == null) {
            return;
        }
        SysFile file = requireFile(fileId);
        if (isExternal(file)) {
            return;
        }
        String extension = extension(file.getFileName());
        if ("图片".equals(category) && !IMAGE_EXTENSIONS.contains(extension)) {
            throw new BizException("图片资料仅支持 JPG、PNG、BMP、GIF、TIFF，保存时将统一转换为 JPG");
        }
        if ("视频".equals(category) && !"mp4".equals(extension)) {
            throw new BizException("视频资料统一使用 MP4 格式，请先转换后再上传");
        }
        if ("文档".equals(category) && !"pdf".equals(extension)) {
            throw new BizException("文档资料统一使用 PDF 格式，请先转换后再上传");
        }
        if (!IMAGE_EXTENSIONS.contains(extension) && !Set.of("mp4", "pdf").contains(extension)) {
            throw new BizException("附件仅支持常见图片、MP4 视频或 PDF 文档");
        }
    }

    /** 上传阶段先计算摘要，后续资料标准化时再次计算，确保元数据与实体文件一致。 */
    public void recordHash(SysFile file) {
        if (file == null || file.getId() == null || !StringUtils.hasText(file.getFilePath())) {
            return;
        }
        Path path = Path.of(file.getFilePath());
        if (!Files.isRegularFile(path)) {
            return;
        }
        file.setFileHash(sha256(path));
        fileMapper.updateById(file);
    }

    /** 按“分类_年代_资料ID”重命名并标准化文件。 图片统一 JPG 且最长边不超过 1920px；MP4、PDF 保持原始编码内容。 */
    public SysFile standardize(Long fileId, String category, String year, Long materialId) {
        if (fileId == null) {
            return null;
        }
        validate(fileId, category);
        SysFile file = requireFile(fileId);
        // 外链只保留真实地址，不下载、改名或写入本地存储。
        if (isExternal(file)) {
            return file;
        }
        Path source = Path.of(file.getFilePath());
        if (!Files.isRegularFile(source)) {
            throw new BizException("附件实体文件不存在，无法标准化入库");
        }

        String extension = extension(file.getFileName());
        boolean image = IMAGE_EXTENSIONS.contains(extension);
        String standardExtension = image ? "jpg" : extension;
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String normalizedYear = year == null ? "" : year.replaceAll("[^0-9A-Za-z]", "");
        if (normalizedYear.isBlank()) {
            normalizedYear = "UNKNOWN";
        }
        String fileName =
                categoryCode(category)
                        + "_"
                        + normalizedYear
                        + "_"
                        + materialId
                        + "."
                        + standardExtension;
        Path targetDir = Path.of(uploadDir, "standard", dateDir);
        Path target = targetDir.resolve(fileName);
        boolean samePath =
                source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize());
        try {
            Files.createDirectories(targetDir);
            // 已标准化的文件重复保存时不重复压缩，避免 JPG 画质逐次损失。
            if (image && !samePath) {
                writeStandardJpeg(source, target);
            } else if (!samePath) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }

            String oldPath = file.getFilePath();
            file.setFileName(fileName);
            file.setFilePath(target.toAbsolutePath().toString());
            file.setFileUrl("/files/standard/" + dateDir + "/" + fileName);
            file.setFileSize(Files.size(target));
            file.setContentType(
                    image
                            ? "image/jpeg"
                            : "mp4".equals(extension) ? "video/mp4" : "application/pdf");
            file.setFileHash(sha256(target));
            CloudStorageService.CloudUploadResult cloud =
                    cloudStorageService.put(target, "materials/" + dateDir + "/" + fileName);
            file.setCloudKey(cloud.key());
            file.setCloudStatus(cloud.status());
            fileMapper.updateById(file);

            // 文件记录已经切换到新路径，再清理旧实体；相同路径说明是重复保存，无需删除。
            if (oldPath != null
                    && !Path.of(oldPath)
                            .toAbsolutePath()
                            .normalize()
                            .equals(target.toAbsolutePath().normalize())) {
                Files.deleteIfExists(Path.of(oldPath));
            }
            return file;
        } catch (IOException e) {
            throw new BizException("史料文件标准化失败: " + e.getMessage());
        }
    }

    /** 图片先写临时文件再替换目标，避免源文件与目标文件相同时截断原图。 */
    private void writeStandardJpeg(Path source, Path target) throws IOException {
        BufferedImage original;
        try (InputStream input = Files.newInputStream(source)) {
            original = ImageIO.read(input);
        }
        if (original == null) {
            throw new BizException("图片内容无法识别，请重新上传有效图片");
        }
        double scale =
                Math.min(
                        1D,
                        MAX_IMAGE_SIDE * 1D / Math.max(original.getWidth(), original.getHeight()));
        int width = Math.max(1, (int) Math.round(original.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(original.getHeight() * scale));
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = output.createGraphics();
        try {
            graphics.setRenderingHint(
                    java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(original, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        Path temp = Files.createTempFile(target.getParent(), ".standard-", ".jpg");
        try {
            if (!ImageIO.write(output, "jpg", temp.toFile())) {
                throw new BizException("当前环境不支持 JPG 编码");
            }
            try {
                Files.move(
                        temp,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private SysFile requireFile(Long fileId) {
        SysFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new BizException("附件记录不存在");
        }
        return file;
    }

    private boolean isExternal(SysFile file) {
        String url = file.getFileUrl();
        return !StringUtils.hasText(file.getFilePath())
                && url != null
                && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private String extension(String name) {
        if (name == null || !name.contains(".")) {
            return "";
        }
        return name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String categoryCode(String category) {
        if (category == null) {
            return "OTHER";
        }
        return switch (category) {
            case "图片" -> "IMAGE";
            case "视频" -> "VIDEO";
            case "文档" -> "DOC";
            case "荣誉" -> "HONOR";
            case "人物" -> "PEOPLE";
            case "活动" -> "ACTIVITY";
            case "大事记" -> "EVENT";
            case "案例" -> "CASE";
            case "校庆" -> "ANNIVERSARY";
            case "设计参考" -> "DESIGN";
            case "文案参考" -> "COPY";
            case "布局参考" -> "LAYOUT";
            case "功能参考" -> "FUNCTION";
            default -> "OTHER";
        };
    }

    public static String sha256(Path path) {
        try (InputStream input = Files.newInputStream(path)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int length;
            while ((length = input.read(buffer)) >= 0) {
                digest.update(buffer, 0, length);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception e) {
            throw new BizException("文件摘要计算失败: " + e.getMessage());
        }
    }
}
