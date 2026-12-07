package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.AuditDTO;
import com.nhyz.xsg.entity.dto.SubmissionSaveDTO;
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.entity.po.ColSubmission;
import com.nhyz.xsg.entity.po.ColSubmissionFile;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.DonorVO;
import com.nhyz.xsg.entity.vo.PublicSubmissionVO;
import com.nhyz.xsg.entity.vo.SubmissionDetailVO;
import com.nhyz.xsg.entity.vo.SubmissionVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.ColCampaignMapper;
import com.nhyz.xsg.mapper.ColSubmissionFileMapper;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.business.ColSubmissionService;
import com.nhyz.xsg.service.business.SensitiveContentService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 征集投稿服务实现
 *
 * <p>公众投稿进入 PENDING 待审; 后台审核通过后自动把投稿内容(取首个附件)写入 lib_material 资料库, 分类由投稿类型映射; donorList
 * 按捐赠人姓名分组做鸣谢公示
 */
@Service
@RequiredArgsConstructor
public class ColSubmissionServiceImpl extends ServiceImpl<ColSubmissionMapper, ColSubmission>
        implements ColSubmissionService {

    /** 投稿类型 → 资料库分类 */
    private static final Map<String, String> CATEGORY_MAP =
            Map.of(
                    "IMAGE", "图片",
                    "VIDEO", "视频",
                    "TEXT", "文档",
                    "OBJECT", "图片",
                    "OTHER", "文档");

    private final ColCampaignMapper campaignMapper;
    private final ColSubmissionFileMapper submissionFileMapper;
    private final SysFileMapper sysFileMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final SensitiveContentService sensitiveContentService;
    private final com.nhyz.xsg.service.business.FileStandardizationService standardizationService;

    @Override
    public Page<SubmissionVO> pageQuery(
            long current, long size, Long campaignId, String status, String materialType) {
        Page<ColSubmission> page =
                baseMapper.selectPageByCondition(
                        new Page<>(current, size), campaignId, status, materialType);
        List<ColSubmission> records = page.getRecords();

        // 批量取活动标题, 避免逐条查询
        List<Long> campaignIds =
                records.stream().map(ColSubmission::getCampaignId).distinct().toList();
        Map<Long, ColCampaign> campaignMap =
                campaignIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : campaignMapper.selectBatchIds(campaignIds).stream()
                                .collect(Collectors.toMap(ColCampaign::getId, Function.identity()));

        // 按投稿分组统计附件数, 一次 SQL 完成
        List<Long> submissionIds = records.stream().map(ColSubmission::getId).toList();
        Map<Long, Long> fileCountMap =
                submissionIds.isEmpty()
                        ? java.util.Collections.emptyMap()
                        : submissionFileMapper.selectCountsBySubmissionIds(submissionIds).stream()
                                .collect(
                                        Collectors.toMap(
                                                m -> ((Number) m.get("submissionId")).longValue(),
                                                m -> ((Number) m.get("cnt")).longValue()));

        Page<SubmissionVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                s -> {
                                    SubmissionVO vo = new SubmissionVO();
                                    BeanUtils.copyProperties(s, vo);
                                    ColCampaign campaign = campaignMap.get(s.getCampaignId());
                                    vo.setCampaignTitle(
                                            campaign != null ? campaign.getTitle() : null);
                                    vo.setFileCount(fileCountMap.getOrDefault(s.getId(), 0L));
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public Page<PublicSubmissionVO> publicPageQuery(long current, long size, Long campaignId) {
        Page<ColSubmission> page =
                baseMapper.selectPublicPage(new Page<>(current, size), campaignId);
        Page<PublicSubmissionVO> voPage =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                page.getRecords().stream()
                        .map(
                                submission -> {
                                    PublicSubmissionVO vo = new PublicSubmissionVO();
                                    vo.setId(submission.getId());
                                    vo.setCampaignId(submission.getCampaignId());
                                    vo.setTitle(submission.getTitle());
                                    vo.setMaterialType(submission.getMaterialType());
                                    vo.setEra(submission.getEra());
                                    vo.setDescription(submission.getDescription());
                                    boolean anonymous =
                                            submission.getIsAnonymous() != null
                                                    && submission.getIsAnonymous() == 1;
                                    vo.setDonorName(
                                            anonymous
                                                            || !StringUtils.hasText(
                                                                    submission.getContributorName())
                                                    ? "匿名"
                                                    : submission.getContributorName());
                                    vo.setCreateTime(submission.getCreateTime());
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public SubmissionDetailVO detail(Long id) {
        ColSubmission submission = getById(id);
        if (submission == null) {
            throw new BizException("投稿不存在");
        }
        SubmissionDetailVO vo = new SubmissionDetailVO();
        BeanUtils.copyProperties(submission, vo);
        ColCampaign campaign = campaignMapper.selectById(submission.getCampaignId());
        vo.setCampaignTitle(campaign != null ? campaign.getTitle() : null);

        List<ColSubmissionFile> links = submissionFileMapper.selectBySubmissionId(id);
        vo.setFileCount((long) links.size());
        if (!links.isEmpty()) {
            List<Long> fileIds = links.stream().map(ColSubmissionFile::getFileId).toList();
            Map<Long, SysFile> fileMap =
                    sysFileMapper.selectBatchIds(fileIds).stream()
                            .collect(Collectors.toMap(SysFile::getId, Function.identity()));
            vo.setFiles(
                    links.stream()
                            .map(
                                    link -> {
                                        SubmissionDetailVO.FileItem item =
                                                new SubmissionDetailVO.FileItem();
                                        item.setFileId(link.getFileId());
                                        SysFile sysFile = fileMap.get(link.getFileId());
                                        if (sysFile != null) {
                                            item.setFileName(sysFile.getOriginalName());
                                            item.setFileUrl(sysFile.getFileUrl());
                                        }
                                        return item;
                                    })
                            .toList());
        } else {
            vo.setFiles(List.of());
        }
        return vo;
    }

    @Override
    @Transactional
    public void submit(SubmissionSaveDTO dto) {
        ColCampaign campaign = campaignMapper.selectById(dto.getCampaignId());
        if (campaign == null) {
            throw new BizException("征集活动不存在");
        }
        if (!ColCampaign.STATUS_PUBLISHED.equals(campaign.getStatus())) {
            throw new BizException("该活动不在征集中, 无法投稿");
        }
        if (dto.getMaterialType() != null && !CATEGORY_MAP.containsKey(dto.getMaterialType())) {
            throw new BizException("非法资料类型: " + dto.getMaterialType());
        }

        ColSubmission submission = new ColSubmission();
        submission.setCampaignId(dto.getCampaignId());
        // 匿名投稿未留姓名时统一显示"匿名"
        boolean anonymous = dto.getIsAnonymous() != null && dto.getIsAnonymous() == 1;
        submission.setIsAnonymous(anonymous ? 1 : 0);
        String name = dto.getContributorName();
        submission.setContributorName(anonymous && !StringUtils.hasText(name) ? "匿名" : name);
        submission.setContact(dto.getContact());
        submission.setMaterialType(dto.getMaterialType());
        submission.setTitle(dto.getTitle());
        submission.setDescription(dto.getDescription());
        submission.setEra(dto.getEra());
        // 命中敏感词仍保留投稿并进入 PENDING，由审核人员结合命中词人工判断。
        SensitiveContentService.ScanResult scan =
                sensitiveContentService.scan(submission.getTitle(), submission.getDescription());
        submission.setSensitiveFlag(scan.hit() ? 1 : 0);
        submission.setHitWords(scan.hit() ? String.join(",", scan.hitWords()) : null);
        submission.setStatus(ColSubmission.STATUS_PENDING);
        save(submission);

        // 附件关联: 已上传的文件ID逐个建立投稿-文件关联
        if (dto.getFileIds() != null && !dto.getFileIds().isEmpty()) {
            for (Long fileId : dto.getFileIds()) {
                ColSubmissionFile link = new ColSubmissionFile();
                link.setSubmissionId(submission.getId());
                link.setFileId(fileId);
                submissionFileMapper.insert(link);
            }
        }
    }

    @Override
    @Transactional
    public void audit(Long id, AuditDTO dto) {
        if (!com.nhyz.xsg.security.SecurityUtil.canAuditExternal()) {
            throw new BizException(403, "无外部审核权限");
        }
        if (!List.of(ColSubmission.STATUS_APPROVED, ColSubmission.STATUS_REJECTED)
                .contains(dto.getStatus())) {
            throw new BizException("审核状态只能为 APPROVED 或 REJECTED");
        }
        ColSubmission submission = getById(id);
        if (submission == null) {
            throw new BizException("投稿不存在");
        }
        if (!ColSubmission.STATUS_PENDING.equals(submission.getStatus())) {
            throw new BizException("仅待审核状态可审核");
        }
        submission.setStatus(dto.getStatus());
        submission.setAuditRemark(dto.getAuditRemark());
        if (StringUtils.hasText(dto.getDonorInfo())) {
            submission.setDonorInfo(dto.getDonorInfo());
        }
        updateById(submission);

        // 审核通过后每个附件分别形成一条标准化资料，避免多附件投稿只入库第一个文件。
        if (ColSubmission.STATUS_APPROVED.equals(dto.getStatus())) {
            List<ColSubmissionFile> links = submissionFileMapper.selectBySubmissionIdOrderById(id);
            String category =
                    StringUtils.hasText(dto.getCategory())
                            ? dto.getCategory()
                            : CATEGORY_MAP.getOrDefault(submission.getMaterialType(), "文档");
            if ("校庆".equals(category) && !StringUtils.hasText(dto.getAnniversaryType())) {
                throw new BizException("归档至校庆专库时必须选择校庆资料类型");
            }
            List<Long> fileIds =
                    links.stream()
                            .map(ColSubmissionFile::getFileId)
                            .collect(
                                    java.util.stream.Collectors.toCollection(
                                            java.util.ArrayList::new));
            if (fileIds.isEmpty()) {
                fileIds.add(null);
            }
            // 先校验全部附件，再移动任何实体文件，避免第二个附件不合规时破坏第一个附件的记录。
            for (Long fileId : fileIds) {
                standardizationService.validate(fileId, category);
            }
            boolean anonymous =
                    submission.getIsAnonymous() != null && submission.getIsAnonymous() == 1;
            for (int i = 0; i < fileIds.size(); i++) {
                Long fileId = fileIds.get(i);
                LibMaterial material = new LibMaterial();
                material.setCategory(category);
                material.setTitle(
                        submission.getTitle() + (fileIds.size() > 1 ? "（附件" + (i + 1) + "）" : ""));
                material.setDescription(submission.getDescription());
                material.setYear(submission.getEra());
                material.setEdition("校庆".equals(category) ? dto.getEdition() : null);
                material.setAnniversaryType(
                        "校庆".equals(category) ? dto.getAnniversaryType() : null);
                material.setFileId(fileId);
                material.setSource(anonymous ? "匿名捐赠" : submission.getContributorName());
                material.setSourceType("征集");
                material.setStatus("ENABLED");
                libMaterialMapper.insert(material);
                standardizationService.standardize(
                        fileId, category, material.getYear(), material.getId());
            }
        }
    }

    @Override
    @Transactional
    public void deleteSubmission(Long id) {
        ColSubmission submission = getById(id);
        if (submission == null) {
            throw new BizException("投稿不存在");
        }
        removeById(id);
        submissionFileMapper.deleteBySubmissionId(id);
    }

    @Override
    public List<DonorVO> donorList() {
        List<Map<String, Object>> rows = baseMapper.selectDonorCounts();
        return rows.stream()
                .map(
                        row -> {
                            DonorVO vo = new DonorVO();
                            vo.setName((String) row.get("name"));
                            vo.setCount(((Number) row.get("count")).longValue());
                            return vo;
                        })
                .toList();
    }
}
