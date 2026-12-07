package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.PmBudgetFile;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineEvent;
import com.nhyz.xsg.entity.po.PmOutlineFile;
import com.nhyz.xsg.entity.po.PmOutlineReview;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.PmResultPackage;
import com.nhyz.xsg.entity.po.PortalPage;
import com.nhyz.xsg.entity.po.PortalPageVersion;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.ResultPackageVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PmBudgetFileMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmOutlineEventMapper;
import com.nhyz.xsg.mapper.PmOutlineFileMapper;
import com.nhyz.xsg.mapper.PmOutlineReviewMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmResultPackageMapper;
import com.nhyz.xsg.mapper.PortalPageMapper;
import com.nhyz.xsg.mapper.PortalPageVersionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmResultPackageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 成果归档包服务实现。
 *
 * <p>归档包含项目预算及附件、纲要版本/评审/事件及附件、收资清单、资料及实体文件、 门户当前与历史 JSON；所有 ZIP 路径统一净化并处理重名，缺件不会中断整包生成。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PmResultPackageServiceImpl extends ServiceImpl<PmResultPackageMapper, PmResultPackage>
        implements PmResultPackageService {

    private static final String PACKAGE_DIR = "./backups/packages";
    private static final String SUMMARY_ENTRY = "归档内容清单.txt";
    private static final String DEFAULT_SUMMARY =
            "预算CSV及附件；纲要版本/评审/事件及PLAN/EFFECT/DESC/CONSTRUCTION附件；"
                    + "收资清单；资料清单及实体文件；门户当前与历史JSON；缺失文件清单";

    private final PmProjectMapper projectMapper;
    private final PmBudgetItemMapper budgetItemMapper;
    private final PmBudgetFileMapper budgetFileMapper;
    private final PmCollectItemMapper collectItemMapper;
    private final PmOutlineDocMapper outlineDocMapper;
    private final PmOutlineReviewMapper outlineReviewMapper;
    private final PmOutlineEventMapper outlineEventMapper;
    private final PmOutlineFileMapper outlineFileMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final PortalPageMapper portalPageMapper;
    private final PortalPageVersionMapper portalPageVersionMapper;
    private final SysFileMapper sysFileMapper;
    private final SysUserMapper sysUserMapper;
    private final ObjectMapper objectMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    @Transactional
    public ResultPackageVO createPackage(Long projectId, String title, String remark) {
        PmProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        accessService.requireMember(projectId);
        String safeTitle =
                (title == null || title.isBlank()) ? project.getName() + "-成果归档包" : title.trim();
        try {
            Path dir = Path.of(PACKAGE_DIR, String.valueOf(projectId));
            Files.createDirectories(dir);
            String fileName =
                    "result_"
                            + LocalDateTime.now()
                                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                            + ".zip";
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
        accessService.requireMember(projectId);
        return baseMapper.selectByProjectId(projectId).stream().map(this::toVO).toList();
    }

    /** 将项目成果及全库展示配置写入 ZIP 文件。 */
    private void writeZip(PmProject project, Path zipPath) throws IOException {
        Long projectId = project.getId();
        PackageStats stats = new PackageStats();
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            ArchiveWriter archive = new ArchiveWriter(zos);
            archive.text(
                    "项目信息.txt",
                    "项目名称: "
                            + project.getName()
                            + "\n"
                            + "项目简介: "
                            + nullToEmpty(project.getIntro())
                            + "\n"
                            + "项目周期: "
                            + project.getStartDate()
                            + " 至 "
                            + project.getEndDate()
                            + "\n"
                            + "项目状态: "
                            + project.getStatus()
                            + "\n"
                            + "预算总额: "
                            + project.getBudgetTotal()
                            + "\n");

            writeBudgets(projectId, archive, stats);
            writeCollectItems(projectId, archive, stats);
            writeOutlines(projectId, archive, stats);
            writeMaterials(archive, stats);
            writePortalPages(archive, stats);

            archive.text(
                    "缺失文件清单.txt",
                    archive.missing.isEmpty()
                            ? "无缺失文件。\n"
                            : String.join("\n", archive.missing) + "\n");
            String summary = stats.summary(archive.missing.size());
            archive.text(SUMMARY_ENTRY, summary + "\n\n" + DEFAULT_SUMMARY + "\n");
        }
    }

    private void writeBudgets(Long projectId, ArchiveWriter archive, PackageStats stats)
            throws IOException {
        List<PmBudgetItem> budgets = budgetItemMapper.selectByProjectId(projectId);
        stats.budgetCount = budgets.size();
        archive.csv(
                "预算科目.csv",
                "科目ID,科目名称,父级ID,预算额,已用,预留,审核状态,审核意见,用途\n"
                        + budgets.stream()
                                .map(
                                        b ->
                                                b.getId()
                                                        + ","
                                                        + csv(b.getItemName())
                                                        + ","
                                                        + nullToEmpty(b.getParentId())
                                                        + ","
                                                        + nullToEmpty(b.getAmount())
                                                        + ","
                                                        + nullToEmpty(b.getUsedAmount())
                                                        + ","
                                                        + nullToEmpty(b.getReservedAmount())
                                                        + ","
                                                        + csv(b.getReviewStatus())
                                                        + ","
                                                        + csv(b.getReviewRemark())
                                                        + ","
                                                        + csv(b.getPurpose()))
                                .collect(Collectors.joining("\n")));

        List<PmBudgetFile> budgetFiles = budgetFileMapper.selectByProjectId(projectId);
        Map<Long, PmBudgetItem> itemMap =
                budgets.stream()
                        .collect(Collectors.toMap(PmBudgetItem::getId, Function.identity()));
        Map<Long, SysFile> fileMap =
                loadFiles(budgetFiles.stream().map(PmBudgetFile::getFileId).toList());
        List<String> attachmentRows = new ArrayList<>();
        for (PmBudgetFile relation : budgetFiles) {
            SysFile file = fileMap.get(relation.getFileId());
            PmBudgetItem item =
                    relation.getItemId() == null ? null : itemMap.get(relation.getItemId());
            String itemName =
                    item == null ? "未关联科目" : relation.getItemId() + "_" + item.getItemName();
            String entryName =
                    "预算附件/"
                            + itemName
                            + "/"
                            + nullToEmpty(relation.getFileKind())
                            + "/"
                            + originalName(file, relation.getFileId());
            boolean written =
                    archive.file(
                            entryName,
                            file,
                            "预算附件关联ID=" + relation.getId() + "，文件ID=" + relation.getFileId());
            if (written) {
                stats.budgetFileCount++;
            }
            attachmentRows.add(
                    relation.getId()
                            + ","
                            + nullToEmpty(relation.getItemId())
                            + ","
                            + csv(item == null ? null : item.getItemName())
                            + ","
                            + csv(relation.getFileKind())
                            + ","
                            + relation.getFileId()
                            + ","
                            + csv(file == null ? null : file.getOriginalName())
                            + ","
                            + (written ? "已归档" : "缺失"));
        }
        archive.csv(
                "预算附件清单.csv",
                "关联ID,科目ID,科目名称,文件类型,文件ID,原文件名,归档状态\n" + String.join("\n", attachmentRows));
    }

    private void writeCollectItems(Long projectId, ArchiveWriter archive, PackageStats stats)
            throws IOException {
        List<PmCollectItem> collectItems = collectItemMapper.selectByProjectId(projectId);
        stats.collectCount = collectItems.size();
        archive.csv(
                "收资清单.csv",
                "收资项ID,收资项,板块,必收,状态,备注\n"
                        + collectItems.stream()
                                .map(
                                        c ->
                                                c.getId()
                                                        + ","
                                                        + csv(c.getItemName())
                                                        + ","
                                                        + csv(c.getSectionCode())
                                                        + ","
                                                        + (c.getRequired() != null
                                                                        && c.getRequired() == 1
                                                                ? "必收"
                                                                : "选收")
                                                        + ","
                                                        + csv(c.getStatus())
                                                        + ","
                                                        + csv(c.getRemark()))
                                .collect(Collectors.joining("\n")));
    }

    private void writeOutlines(Long projectId, ArchiveWriter archive, PackageStats stats)
            throws IOException {
        List<PmOutlineDoc> outlines = outlineDocMapper.selectByProjectId(projectId);
        stats.outlineCount = outlines.size();
        StringBuilder outlineText = new StringBuilder();
        for (PmOutlineDoc doc : outlines) {
            outlineText
                    .append("========== ")
                    .append(doc.getDocType())
                    .append(" V")
                    .append(doc.getVersionNo())
                    .append(" ")
                    .append(doc.getTitle())
                    .append("（")
                    .append(doc.getStatus())
                    .append("） ==========\n")
                    .append("版本备注: ")
                    .append(nullToEmpty(doc.getRemark()))
                    .append("\n")
                    .append(nullToEmpty(doc.getContent()))
                    .append("\n\n");
        }
        archive.text("纲要版本.txt", outlineText.toString());

        List<Long> outlineIds = outlines.stream().map(PmOutlineDoc::getId).toList();
        List<PmOutlineReview> reviews =
                outlineIds.isEmpty()
                        ? List.of()
                        : outlineReviewMapper.selectByOutlineIds(outlineIds);
        stats.reviewCount = reviews.size();
        archive.csv(
                "纲要评审.csv",
                "评审ID,纲要版本ID,评审人ID,结论,评审意见,评审时间\n"
                        + reviews.stream()
                                .map(
                                        r ->
                                                r.getId()
                                                        + ","
                                                        + r.getOutlineId()
                                                        + ","
                                                        + nullToEmpty(r.getReviewerId())
                                                        + ","
                                                        + csv(r.getResult())
                                                        + ","
                                                        + csv(r.getOpinion())
                                                        + ","
                                                        + nullToEmpty(r.getCreateTime()))
                                .collect(Collectors.joining("\n")));

        List<PmOutlineEvent> events = outlineEventMapper.selectByProjectId(projectId);
        stats.eventCount = events.size();
        archive.csv(
                "纲要事件.csv",
                "事件ID,纲要版本ID,事件类型,标题,详情,操作人ID,操作时间\n"
                        + events.stream()
                                .map(
                                        e ->
                                                e.getId()
                                                        + ","
                                                        + e.getOutlineId()
                                                        + ","
                                                        + csv(e.getEventType())
                                                        + ","
                                                        + csv(e.getTitle())
                                                        + ","
                                                        + csv(e.getDescription())
                                                        + ","
                                                        + nullToEmpty(e.getOperatorId())
                                                        + ","
                                                        + nullToEmpty(e.getCreateTime()))
                                .collect(Collectors.joining("\n")));

        List<PmOutlineFile> outlineFiles =
                outlineIds.isEmpty() ? List.of() : outlineFileMapper.selectByOutlineIds(outlineIds);
        Map<Long, PmOutlineDoc> docMap =
                outlines.stream()
                        .collect(Collectors.toMap(PmOutlineDoc::getId, Function.identity()));
        Map<Long, SysFile> fileMap =
                loadFiles(outlineFiles.stream().map(PmOutlineFile::getFileId).toList());
        for (PmOutlineFile relation : outlineFiles) {
            SysFile file = fileMap.get(relation.getFileId());
            PmOutlineDoc doc = docMap.get(relation.getOutlineId());
            String version = doc == null ? "未知版本" : doc.getDocType() + "_V" + doc.getVersionNo();
            boolean written =
                    archive.file(
                            "纲要附件/"
                                    + version
                                    + "/"
                                    + relation.getFileKind()
                                    + "/"
                                    + originalName(file, relation.getFileId()),
                            file,
                            "纲要附件关联ID=" + relation.getId() + "，文件ID=" + relation.getFileId());
            if (written) {
                stats.outlineFileCount++;
            }
        }
    }

    private void writeMaterials(ArchiveWriter archive, PackageStats stats) throws IOException {
        List<LibMaterial> materials = libMaterialMapper.selectList(null);
        stats.materialCount = materials.size();
        archive.csv(
                "资料清单.csv",
                "资料ID,标题,分类,届别,年份,标签,描述,来源,来源类型,文件ID\n"
                        + materials.stream()
                                .map(
                                        m ->
                                                m.getId()
                                                        + ","
                                                        + csv(m.getTitle())
                                                        + ","
                                                        + csv(m.getCategory())
                                                        + ","
                                                        + csv(m.getEdition())
                                                        + ","
                                                        + csv(m.getYear())
                                                        + ","
                                                        + csv(m.getTags())
                                                        + ","
                                                        + csv(m.getDescription())
                                                        + ","
                                                        + csv(m.getSource())
                                                        + ","
                                                        + csv(m.getSourceType())
                                                        + ","
                                                        + nullToEmpty(m.getFileId()))
                                .collect(Collectors.joining("\n")));

        Map<Long, SysFile> fileMap =
                loadFiles(materials.stream().map(LibMaterial::getFileId).toList());
        for (LibMaterial material : materials) {
            SysFile file = fileMap.get(material.getFileId());
            boolean written =
                    archive.file(
                            "资料文件/"
                                    + material.getCategory()
                                    + "/"
                                    + material.getId()
                                    + "_"
                                    + material.getTitle()
                                    + "/"
                                    + originalName(file, material.getFileId()),
                            file,
                            "资料ID=" + material.getId() + "，文件ID=" + material.getFileId());
            if (written) {
                stats.materialFileCount++;
            }
        }
    }

    private void writePortalPages(ArchiveWriter archive, PackageStats stats) throws IOException {
        Set<String> localFileUrls = new HashSet<>();
        List<PortalPage> pages = portalPageMapper.selectAllOrdered();
        stats.portalPageCount = pages.size();
        for (PortalPage page : pages) {
            collectLocalFileUrls(page.getBlocksJson(), localFileUrls);
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("id", page.getId());
            json.put("name", page.getName());
            json.put("sectionCode", page.getSectionCode());
            json.put("status", page.getStatus());
            json.put("blocks", jsonValue(page.getBlocksJson()));
            json.put("deviceConfig", jsonValue(page.getDeviceConfigJson()));
            json.put("publishTime", page.getPublishTime());
            json.put("creatorId", page.getCreatorId());
            json.put("createTime", page.getCreateTime());
            json.put("updateTime", page.getUpdateTime());
            archive.json(
                    "门户页面/当前/portal_page_" + page.getId() + "_" + page.getName() + ".json", json);
        }

        List<PortalPageVersion> versions = portalPageVersionMapper.selectAllOrdered();
        stats.portalVersionCount = versions.size();
        for (PortalPageVersion version : versions) {
            collectLocalFileUrls(version.getBlocksJson(), localFileUrls);
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("id", version.getId());
            json.put("pageId", version.getPageId());
            json.put("versionNo", version.getVersionNo());
            json.put("pageStatus", version.getPageStatus());
            json.put("action", version.getAction());
            json.put("remark", version.getRemark());
            json.put("blocks", jsonValue(version.getBlocksJson()));
            json.put("deviceConfig", jsonValue(version.getDeviceConfigJson()));
            json.put("operatorId", version.getOperatorId());
            json.put("createTime", version.getCreateTime());
            archive.json(
                    "门户页面/历史/portal_page_version_"
                            + version.getPageId()
                            + "_V"
                            + version.getVersionNo()
                            + ".json",
                    json);
        }

        // 页面引用的图片、视频等本地上传文件随页面 JSON 一起备份，外部链接不下载。
        if (!localFileUrls.isEmpty()) {
            List<SysFile> files = sysFileMapper.selectByFileUrls(localFileUrls);
            for (SysFile file : files) {
                boolean written =
                        archive.file(
                                "门户页面/页面文件/"
                                        + file.getId()
                                        + "_"
                                        + originalName(file, file.getId()),
                                file,
                                "可视化页面文件ID=" + file.getId());
                if (written) {
                    stats.portalFileCount++;
                }
            }
            for (String url : localFileUrls) {
                if (files.stream().noneMatch(file -> url.equals(file.getFileUrl()))) {
                    archive.missing.add("可视化页面引用=" + url + "：sys_file 记录不存在");
                }
            }
        }
    }

    /** 递归提取区块中的 fileUrl/url/src，仅接受本站 /files/ 相对地址。 */
    private void collectLocalFileUrls(String json, Set<String> result) {
        if (json == null || json.isBlank()) {
            return;
        }
        try {
            collectLocalFileUrls(objectMapper.readTree(json), result);
        } catch (IOException ignored) {
            // 非 JSON 内容仍作为文本快照归档，不中断其他页面。
        }
    }

    private void collectLocalFileUrls(
            com.fasterxml.jackson.databind.JsonNode node, Set<String> result) {
        if (node == null) {
            return;
        }
        if (node.isTextual() && node.asText().startsWith("/files/")) {
            result.add(node.asText());
            return;
        }
        if (node.isContainerNode()) {
            node.forEach(child -> collectLocalFileUrls(child, result));
        }
    }

    private Object jsonValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(value);
        } catch (IOException e) {
            return value;
        }
    }

    private Map<Long, SysFile> loadFiles(Collection<Long> fileIds) {
        List<Long> ids =
                fileIds == null
                        ? List.of()
                        : fileIds.stream().filter(id -> id != null).distinct().toList();
        if (ids.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return sysFileMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(SysFile::getId, Function.identity(), (a, b) -> a));
    }

    private String originalName(SysFile file, Long fileId) {
        if (file == null) {
            return "file_" + fileId;
        }
        if (file.getOriginalName() != null && !file.getOriginalName().isBlank()) {
            return file.getOriginalName();
        }
        return file.getFileName() == null ? "file_" + file.getId() : file.getFileName();
    }

    private String readSummary(PmResultPackage record) {
        if (record.getFilePath() == null) {
            return DEFAULT_SUMMARY;
        }
        try (ZipFile zip = new ZipFile(record.getFilePath())) {
            ZipEntry entry = zip.getEntry(SUMMARY_ENTRY);
            if (entry == null || entry.getSize() > 64 * 1024) {
                return DEFAULT_SUMMARY;
            }
            try (InputStream in = zip.getInputStream(entry)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            }
        } catch (Exception e) {
            log.warn("读取归档内容摘要失败: {} {}", record.getId(), e.getMessage());
            return DEFAULT_SUMMARY;
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String nullToEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private ResultPackageVO toVO(PmResultPackage record) {
        ResultPackageVO vo = new ResultPackageVO();
        vo.setId(record.getId());
        vo.setProjectId(record.getProjectId());
        vo.setTitle(record.getTitle());
        vo.setRemark(record.getRemark());
        vo.setFileSize(record.getFileSize());
        vo.setStatus(record.getStatus());
        vo.setContentSummary(readSummary(record));
        vo.setCreateTime(record.getCreateTime());
        if (record.getCreatorId() != null) {
            SysUser user = sysUserMapper.selectById(record.getCreatorId());
            vo.setCreatorName(user != null ? user.getNickname() : null);
        }
        return vo;
    }

    /** ZIP 条目统一出口：安全路径、重名加序号、文件缺失登记。 */
    private class ArchiveWriter {
        private final ZipOutputStream zos;
        private final Set<String> entryNames = new HashSet<>();
        private final List<String> missing = new ArrayList<>();

        private ArchiveWriter(ZipOutputStream zos) {
            this.zos = zos;
        }

        private void text(String entryName, String content) throws IOException {
            writeBytes(
                    entryName, (content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
        }

        private void csv(String entryName, String content) throws IOException {
            byte[] body = (content == null ? "" : content).getBytes(StandardCharsets.UTF_8);
            byte[] bomBody = new byte[body.length + 3];
            bomBody[0] = (byte) 0xEF;
            bomBody[1] = (byte) 0xBB;
            bomBody[2] = (byte) 0xBF;
            System.arraycopy(body, 0, bomBody, 3, body.length);
            writeBytes(entryName, bomBody);
        }

        private void json(String entryName, Object value) throws IOException {
            text(
                    entryName,
                    objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(value));
        }

        private boolean file(String entryName, SysFile file, String owner) {
            if (file == null) {
                missing.add(owner + "：sys_file 记录不存在");
                return false;
            }
            if (file.getFilePath() == null || file.getFilePath().isBlank()) {
                missing.add(owner + "，文件=" + nullToEmpty(file.getOriginalName()) + "：存储路径为空");
                return false;
            }
            try {
                Path source = Path.of(file.getFilePath());
                if (!Files.isRegularFile(source)) {
                    missing.add(owner + "，文件=" + nullToEmpty(file.getOriginalName()) + "：实体文件不存在");
                    return false;
                }
                zos.putNextEntry(new ZipEntry(uniqueName(entryName)));
                Files.copy(source, zos);
                zos.closeEntry();
                return true;
            } catch (Exception e) {
                try {
                    zos.closeEntry();
                } catch (Exception ignored) {
                    // 保留原始读取异常，继续归档其他文件。
                }
                missing.add(
                        owner
                                + "，文件="
                                + nullToEmpty(file.getOriginalName())
                                + "：读取失败（"
                                + e.getClass().getSimpleName()
                                + "）");
                return false;
            }
        }

        private void writeBytes(String entryName, byte[] content) throws IOException {
            zos.putNextEntry(new ZipEntry(uniqueName(entryName)));
            zos.write(content);
            zos.closeEntry();
        }

        private String uniqueName(String entryName) {
            String safeName = safeEntryName(entryName);
            if (entryNames.add(safeName)) {
                return safeName;
            }
            int slash = safeName.lastIndexOf('/');
            int dot = safeName.lastIndexOf('.');
            int split = dot > slash ? dot : safeName.length();
            String base = safeName.substring(0, split);
            String extension = safeName.substring(split);
            int sequence = 2;
            String candidate;
            do {
                candidate = base + "_" + sequence++ + extension;
            } while (!entryNames.add(candidate));
            return candidate;
        }

        private String safeEntryName(String entryName) {
            String normalized = nullToEmpty(entryName).replace('\\', '/');
            String[] segments = normalized.split("/");
            List<String> safeSegments = new ArrayList<>();
            for (String segment : segments) {
                String safe = segment.replaceAll("[\\p{Cntrl}:?*\"<>|]", "_").trim();
                if (safe.isBlank() || ".".equals(safe)) {
                    continue;
                }
                if ("..".equals(safe)) {
                    safe = "__";
                }
                safeSegments.add(safe);
            }
            return safeSegments.isEmpty() ? "未命名" : String.join("/", safeSegments);
        }
    }

    private static class PackageStats {
        private int budgetCount;
        private int budgetFileCount;
        private int collectCount;
        private int outlineCount;
        private int reviewCount;
        private int eventCount;
        private int outlineFileCount;
        private int materialCount;
        private int materialFileCount;
        private int portalPageCount;
        private int portalVersionCount;
        private int portalFileCount;

        private String summary(int missingCount) {
            return "预算科目 "
                    + budgetCount
                    + " 项、预算附件 "
                    + budgetFileCount
                    + " 个；"
                    + "纲要版本 "
                    + outlineCount
                    + " 个、评审 "
                    + reviewCount
                    + " 条、事件 "
                    + eventCount
                    + " 条、纲要附件 "
                    + outlineFileCount
                    + " 个；收资项 "
                    + collectCount
                    + " 项；资料 "
                    + materialCount
                    + " 项、资料实体文件 "
                    + materialFileCount
                    + " 个；门户当前页面 "
                    + portalPageCount
                    + " 个、历史版本 "
                    + portalVersionCount
                    + " 个、页面实体文件 "
                    + portalFileCount
                    + " 个；缺失文件 "
                    + missingCount
                    + " 个。";
        }
    }
}
