package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PortalPage;
import com.nhyz.xsg.entity.po.PortalPageVersion;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PortalPageMapper;
import com.nhyz.xsg.mapper.PortalPageVersionMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PortalPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 可视化编辑页面服务实现
 */
@Service
@RequiredArgsConstructor
public class PortalPageServiceImpl extends ServiceImpl<PortalPageMapper, PortalPage>
        implements PortalPageService {

    private final PortalPageVersionMapper versionMapper;

    @Override
    @Transactional
    public void savePage(PortalPage page) {
        requireAdmin();
        if (!StringUtils.hasText(page.getName())) {
            throw new BizException("页面名称不能为空");
        }
        if (page.getId() == null) {
            page.setStatus("DRAFT");
            page.setCreatorId(SecurityUtil.getUserId());
            save(page);
        } else {
            PortalPage existing = getRequiredPage(page.getId());
            // 保存草稿不改变发布状态，状态只能由发布/下架接口修改。
            page.setStatus(existing.getStatus());
            page.setPublishTime(existing.getPublishTime());
            page.setCreatorId(existing.getCreatorId());
            updateById(page);
        }
        createSnapshot(getRequiredPage(page.getId()), "SAVE", "保存页面");
    }

    @Override
    @Transactional
    public void changeStatus(Long id, String status) {
        requireAdmin();
        PortalPage page = getRequiredPage(id);
        if (!List.of("PUBLISHED", "OFFLINE").contains(status)) {
            throw new BizException("非法状态: " + status);
        }
        page.setStatus(status);
        if ("PUBLISHED".equals(status)) {
            page.setPublishTime(LocalDateTime.now());
        }
        updateById(page);
        createSnapshot(page, "PUBLISHED".equals(status) ? "PUBLISH" : "OFFLINE",
                "PUBLISHED".equals(status) ? "发布页面" : "下架页面");
    }

    /** 可视化页面的结构与发布操作仅允许超级管理员执行。 */
    private void requireAdmin() {
        if (!SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可编辑或发布可视化页面");
        }
    }

    @Override
    public PortalPage publishedPage(Long id) {
        PortalPage page = getById(id);
        if (page == null || !"PUBLISHED".equals(page.getStatus())) {
            throw new BizException("页面不存在或未发布");
        }
        return page;
    }

    @Override
    public List<PortalPage> listPages() {
        requireAdmin();
        return list(new LambdaQueryWrapper<PortalPage>().orderByDesc(PortalPage::getId));
    }

    @Override
    public List<PortalPageVersion> listVersions(Long pageId) {
        requireAdmin();
        getRequiredPage(pageId);
        return versionMapper.selectList(new LambdaQueryWrapper<PortalPageVersion>()
                .select(PortalPageVersion::getId, PortalPageVersion::getPageId,
                        PortalPageVersion::getVersionNo, PortalPageVersion::getPageStatus,
                        PortalPageVersion::getAction, PortalPageVersion::getRemark,
                        PortalPageVersion::getOperatorId, PortalPageVersion::getCreateTime)
                .eq(PortalPageVersion::getPageId, pageId)
                .orderByDesc(PortalPageVersion::getVersionNo));
    }

    @Override
    public PortalPageVersion versionDetail(Long pageId, Long versionId) {
        requireAdmin();
        getRequiredPage(pageId);
        PortalPageVersion version = versionMapper.selectById(versionId);
        if (version == null || !pageId.equals(version.getPageId())) {
            throw new BizException("页面版本不存在");
        }
        return version;
    }

    @Override
    @Transactional
    public void restoreVersion(Long pageId, Long versionId) {
        requireAdmin();
        PortalPage page = getRequiredPage(pageId);
        PortalPageVersion version = versionDetail(pageId, versionId);
        page.setBlocksJson(version.getBlocksJson());
        page.setDeviceConfigJson(version.getDeviceConfigJson());
        updateById(page);
        // 恢复只回滚内容，不借助历史快照隐式改变当前发布状态。
        createSnapshot(page, "RESTORE", "恢复自 V" + version.getVersionNo());
    }

    private PortalPage getRequiredPage(Long id) {
        PortalPage page = id == null ? null : getById(id);
        if (page == null) {
            throw new BizException("页面不存在");
        }
        return page;
    }

    private void createSnapshot(PortalPage page, String action, String remark) {
        PortalPageVersion latest = versionMapper.selectOne(new LambdaQueryWrapper<PortalPageVersion>()
                .select(PortalPageVersion::getVersionNo)
                .eq(PortalPageVersion::getPageId, page.getId())
                .orderByDesc(PortalPageVersion::getVersionNo)
                .last("LIMIT 1"));
        PortalPageVersion version = new PortalPageVersion();
        version.setPageId(page.getId());
        version.setVersionNo(latest == null ? 1 : latest.getVersionNo() + 1);
        version.setBlocksJson(page.getBlocksJson());
        version.setDeviceConfigJson(page.getDeviceConfigJson());
        version.setPageStatus(page.getStatus());
        version.setAction(action);
        version.setRemark(remark);
        version.setOperatorId(SecurityUtil.getUserId());
        version.setCreateTime(LocalDateTime.now());
        versionMapper.insert(version);
    }
}
