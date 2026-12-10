package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.CampaignVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.ColCampaignMapper;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.ColCampaignService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 征集活动实现: 活动 CRUD 与状态流转(DRAFT/PUBLISHED/OFFLINE); 列表查询回填封面 URL 与投稿数; 已有投稿的活动禁止删除。 */
@Service
@RequiredArgsConstructor
public class ColCampaignServiceImpl extends ServiceImpl<ColCampaignMapper, ColCampaign>
        implements ColCampaignService {

    private final ColSubmissionMapper submissionMapper;
    private final SysFileMapper sysFileMapper;

    @Override
    public Page<CampaignVO> pageQuery(long current, long size, String title, String status) {
        requireExternalAudit();
        Page<ColCampaign> page =
                baseMapper.selectPageByCondition(new Page<>(current, size), title, status);
        return toVOPage(page);
    }

    @Override
    public Page<CampaignVO> publicPageQuery(long current, long size) {
        Page<ColCampaign> page =
                baseMapper.selectPageByCondition(
                        new Page<>(current, size), null, ColCampaign.STATUS_PUBLISHED);
        return toVOPage(page);
    }

    @Override
    public ColCampaign publicDetail(Long id) {
        ColCampaign campaign = getById(id);
        if (campaign == null || !ColCampaign.STATUS_PUBLISHED.equals(campaign.getStatus())) {
            throw new BizException("征集活动不存在或未发布");
        }
        // 每次查看详情浏览量 +1, 注意并发下存在轻微计数丢失, 业务可接受
        campaign.setViewCount((campaign.getViewCount() == null ? 0 : campaign.getViewCount()) + 1);
        updateById(campaign);
        return campaign;
    }

    @Override
    public void createCampaign(ColCampaign campaign) {
        requireExternalAudit();
        if (!StringUtils.hasText(campaign.getTitle())) {
            throw new BizException("活动标题不能为空");
        }
        campaign.setId(null);
        campaign.setStatus(ColCampaign.STATUS_DRAFT);
        campaign.setViewCount(0);
        save(campaign);
    }

    @Override
    public void updateCampaign(ColCampaign campaign) {
        requireExternalAudit();
        if (campaign.getId() == null) {
            throw new BizException("活动ID不能为空");
        }
        ColCampaign exist = getById(campaign.getId());
        if (exist == null) {
            throw new BizException("征集活动不存在");
        }
        // 不允许通过更新接口改状态/浏览量
        campaign.setStatus(null);
        campaign.setViewCount(null);
        updateById(campaign);
    }

    @Override
    public void updateStatus(Long id, String status) {
        requireExternalAudit();
        if (!List.of(
                        ColCampaign.STATUS_DRAFT,
                        ColCampaign.STATUS_PUBLISHED,
                        ColCampaign.STATUS_OFFLINE)
                .contains(status)) {
            throw new BizException("非法状态: " + status);
        }
        ColCampaign campaign = getById(id);
        if (campaign == null) {
            throw new BizException("征集活动不存在");
        }
        campaign.setStatus(status);
        updateById(campaign);
    }

    @Override
    public void deleteCampaign(Long id) {
        requireExternalAudit();
        ColCampaign campaign = getById(id);
        if (campaign == null) {
            throw new BizException("征集活动不存在");
        }
        // 已有投稿的活动禁止删除, 避免投稿数据成孤儿
        Long count = submissionMapper.countByCampaignId(id);
        if (count != null && count > 0) {
            throw new BizException("该活动已有投稿, 禁止删除");
        }
        removeById(id);
    }

    /** 征集活动后台管理操作统一要求外部审核权限。 */
    private void requireExternalAudit() {
        if (!com.nhyz.xsg.security.SecurityUtil.canAuditExternal()) {
            throw new BizException(403, "无征集活动管理权限");
        }
    }

    private Page<CampaignVO> toVOPage(Page<ColCampaign> page) {
        List<ColCampaign> records = page.getRecords();
        // 封面文件
        List<Long> coverIds =
                records.stream()
                        .map(ColCampaign::getCoverFileId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> coverMap =
                coverIds.isEmpty()
                        ? Map.of()
                        : sysFileMapper.selectBatchIds(coverIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));
        // 投稿数
        List<Long> campaignIds = records.stream().map(ColCampaign::getId).toList();
        Map<Long, Long> countMap =
                campaignIds.isEmpty()
                        ? Map.of()
                        : submissionMapper.selectSubmissionCountsByCampaignIds(campaignIds).stream()
                                .collect(
                                        Collectors.toMap(
                                                m -> ((Number) m.get("campaignId")).longValue(),
                                                m -> ((Number) m.get("cnt")).longValue()));

        Page<CampaignVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                c -> {
                                    CampaignVO vo = new CampaignVO();
                                    BeanUtils.copyProperties(c, vo);
                                    SysFile cover =
                                            c.getCoverFileId() == null
                                                    ? null
                                                    : coverMap.get(c.getCoverFileId());
                                    vo.setCoverUrl(cover != null ? cover.getFileUrl() : null);
                                    vo.setSubmissionCount(countMap.getOrDefault(c.getId(), 0L));
                                    return vo;
                                })
                        .toList());
        return voPage;
    }
}
