package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PortalPage;

import java.util.List;

/**
 * 可视化编辑页面服务接口
 */
public interface PortalPageService extends IService<PortalPage> {

    /**
     * 保存页面（新建或更新区块 JSON）
     *
     * @param page 页面实体（无 id 则新建）
     */
    void savePage(PortalPage page);

    /**
     * 发布/下架页面
     *
     * @param id     页面ID
     * @param status 目标状态 PUBLISHED/OFFLINE
     */
    void changeStatus(Long id, String status);

    /**
     * 查询已发布页面（展厅渲染用）
     *
     * @param id 页面ID
     * @return 已发布页面，未发布抛异常
     */
    PortalPage publishedPage(Long id);

    /**
     * 页面列表（按创建时间倒序）
     */
    List<PortalPage> listPages();
}
