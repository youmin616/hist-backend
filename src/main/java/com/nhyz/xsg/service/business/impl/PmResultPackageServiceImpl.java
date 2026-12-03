package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineFile;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.PmResultPackage;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.ResultPackageVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmOutlineFileMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmResultPackageMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmResultPackageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 成果归档包服务实现
 * <p>按项目把 项目信息/预算科目/收资清单/纲要版本及附件/资料清单 打成 ZIP 归档,
 * 归档后记录锁定(仅可查看与下载, 不可编辑)</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PmResultPackageServiceImpl extends ServiceImpl<PmResultPackageMapper, PmResultPackage>
        implements PmResultPackageService {

    private final PmProjectMapper projectMapper;
    private final PmBudgetItemMapper budgetItemMapper;
    private final PmCollectItemMapper collectItemMapper;
    private final PmOutlineDocMapper outlineDocMapper;
    private final PmOutlineFileMapper outlineFileMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final SysFileMapper sysFileMapper;
    private final SysUserMapper sysUserMapper;

    private static final String PACKAGE_DIR = "./backups/packages";

    @Override
    @Transactional
    public ResultPackageVO createPackage(Long projectId, String title, String remark) {
        PmProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        String safeTitle = (title == null || title.isBlank())
                ? project.getName() + "-成果归档包" : title.trim();
        try {
            Path dir = Path.of(PACKAGE_DIR, String.valueOf(projectId));
            Files.createDirectories(dir);
            String fileName = "result_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".zip";
            Path zipPath = dir.resolve(fileName);
            writeZip(project, zipPath);

            PmResultPackage record = new PmResultPackage();
            record.setProjectId(projectId);
            record.setTitle(safeTitle);
            record.setRemark(remark);
            record.setFilePath(zipPath.toString());
            record.setFileSize(Files.size(zipPath));
            record.setStatus("LOCKED");
            record.setCreatorId(SecurityUtil.getUserId());
            save(record);
            return toVO(record);
        } catch (IOException e) {
            log.error("成果打包失败", e);
            throw new BizException("成果打包失败: " + e.getMessage());
        }
    }

    @Override
    public List<ResultPackageVO> listByProject(Long projectId) {
        return list(new LambdaQueryWrapper<PmResultPackage>()
                        .eq(PmResultPackage::getProjectId, projectId)
                        .orderByDesc(PmResultPackage::getId))
                .stream().map(this::toVO).toList();
    }

    /** 将项目成果写入 ZIP 文件 */
    private void writeZip(PmProject project, Path zipPath) throws IOException {
        Long projectId = project.getId();
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            // 1. 项目信息
            writeText(zos, "项目信息.txt",
                    "项目名称: " + project.getName() + "\n"
                            + "项目简介: " + nullToEmpty(project.getIntro()) + "\n"
                            + "项目周期: " + project.getStartDate() + " 至 " + project.getEndDate() + "\n"
                            + "项目状态: " + project.getStatus() + "\n"
                            + "预算总额: " + project.getBudgetTotal() + "\n");

            // 2. 预算科目
            List<PmBudgetItem> budgets = budgetItemMapper.selectList(
                    new LambdaQueryWrapper<PmBudgetItem>().eq(PmBudgetItem::getProjectId, projectId));
            writeCsv(zos, "预算科目.csv", "科目名称,父级ID,预算额,已用,预留,用途\n" + budgets.stream()
                    .map(b -> csv(b.getItemName()) + "," + b.getParentId() + "," + b.getAmount() + ","
                            + b.getUsedAmount() + "," + b.getReservedAmount() + "," + csv(b.getPurpose()))
                    .collect(Collectors.joining("\n")));

            // 3. 收资清单
            List<PmCollectItem> collectItems = collectItemMapper.selectList(
                    new LambdaQueryWrapper<PmCollectItem>().eq(PmCollectItem::getProjectId, projectId));
            writeCsv(zos, "收资清单.csv", "收资项,板块,必收,状态,备注\n" + collectItems.stream()
                    .map(c -> csv(c.getItemName()) + "," + c.getSectionCode() + ","
                            + (c.getRequired() != null && c.getRequired() == 1 ? "必收" : "选收") + ","
                            + c.getStatus() + "," + csv(c.getRemark()))
                    .collect(Collectors.joining("\n")));

            // 4. 纲要版本(含正文)
            List<PmOutlineDoc> outlines = outlineDocMapper.selectList(
                    new LambdaQueryWrapper<PmOutlineDoc>().eq(PmOutlineDoc::getProjectId, projectId)
                            .orderByAsc(PmOutlineDoc::getDocType).orderByDesc(PmOutlineDoc::getVersionNo));
            StringBuilder outlineText = new StringBuilder();
            for (PmOutlineDoc doc : outlines) {
                outlineText.append("========== ").append(doc.getDocType()).append(" V").append(doc.getVersionNo())
                        .append(" ").append(doc.getTitle()).append("（").append(doc.getStatus()).append("） ==========\n")
                        .append(nullToEmpty(doc.getContent())).append("\n\n");
            }
            writeText(zos, "纲要版本.txt", outlineText.toString());

            // 5. 纲要附件(方案文件/效果图/说明文档, 仅本项目纲要关联的附件)
            List<Long> outlineIds = outlines.stream().map(PmOutlineDoc::getId).toList();
            List<PmOutlineFile> outlineFiles = outlineIds.isEmpty() ? List.of()
                    : outlineFileMapper.selectList(new LambdaQueryWrapper<PmOutlineFile>()
                            .in(PmOutlineFile::getOutlineId, outlineIds));
            Map<Long, SysFile> fileMap = outlineFiles.isEmpty() ? Map.of()
                    : sysFileMapper.selectBatchIds(outlineFiles.stream().map(PmOutlineFile::getFileId).toList())
                            .stream().collect(Collectors.toMap(SysFile::getId, f -> f));
            for (PmOutlineFile of : outlineFiles) {
                SysFile file = fileMap.get(of.getFileId());
                if (file == null || file.getFilePath() == null) {
                    continue;
                }
                Path src = Path.of(file.getFilePath());
                if (Files.exists(src)) {
                    zos.putNextEntry(new ZipEntry("纲要附件/" + of.getFileKind() + "/" + file.getOriginalName()));
                    Files.copy(src, zos);
                    zos.closeEntry();
                }
            }

            // 6. 资料清单(全库)
            List<LibMaterial> materials = libMaterialMapper.selectList(null);
            writeCsv(zos, "资料清单.csv", "标题,分类,届别,年份,标签,来源类型\n" + materials.stream()
                    .map(m -> csv(m.getTitle()) + "," + m.getCategory() + "," + nullToEmpty(m.getEdition()) + ","
                            + nullToEmpty(m.getYear()) + "," + nullToEmpty(m.getTags()) + "," + m.getSourceType())
                    .collect(Collectors.joining("\n")));
        }
    }

    /** 以 UTF-8 写入一个文本条目 */
    private void writeText(ZipOutputStream zos, String entryName, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(entryName));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    /** 以 UTF-8 BOM 写入 CSV 条目(便于 Excel 打开不乱码) */
    private void writeCsv(ZipOutputStream zos, String entryName, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(entryName));
        zos.write(0xEF);
        zos.write(0xBB);
        zos.write(0xBF);
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", "，").replace("\n", " ");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private ResultPackageVO toVO(PmResultPackage record) {
        ResultPackageVO vo = new ResultPackageVO();
        vo.setId(record.getId());
        vo.setProjectId(record.getProjectId());
        vo.setTitle(record.getTitle());
        vo.setRemark(record.getRemark());
        vo.setFileSize(record.getFileSize());
        vo.setStatus(record.getStatus());
        vo.setCreateTime(record.getCreateTime());
        if (record.getCreatorId() != null) {
            SysUser user = sysUserMapper.selectById(record.getCreatorId());
            vo.setCreatorName(user != null ? user.getNickname() : null);
        }
        return vo;
    }
}
