package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PortalPage;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PortalPageMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PortalPageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 可视化编辑页面服务实现
 */
@Service
public class PortalPageServiceImpl extends ServiceImpl<PortalPageMapper, PortalPage>
        implements PortalPageService {

    @Override
    public void savePage(PortalPage page) {
        if (!StringUtils.hasText(page.getName())) {
            throw new BizException("页面名称不能为空");
        }
        if (page.getId() == null) {
            page.setStatus("DRAFT");
            page.setCreatorId(SecurityUtil.getUserId());
        }
        saveOrUpdate(page);
    }

    @Override
    public void changeStatus(Long id, String status) {
        PortalPage page = getById(id);
        if (page == null) {
            throw new BizException("页面不存在");
        }
        if (!List.of("PUBLISHED", "OFFLINE").contains(status)) {
            throw new BizException("非法状态: " + status);
        }
        page.setStatus(status);
        if ("PUBLISHED".equals(status)) {
            page.setPublishTime(LocalDateTime.now());
        }
        updateById(page);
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
        return list(new LambdaQueryWrapper<PortalPage>().orderByDesc(PortalPage::getId));
    }
}
