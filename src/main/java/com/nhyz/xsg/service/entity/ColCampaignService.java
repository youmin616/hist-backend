package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.entity.vo.CampaignVO;

/**
 * 征集活动管理接口
 */
public interface ColCampaignService extends IService<ColCampaign> {

    /**
     * 后台分页查询(含封面URL/投稿数)
     *
     * @param current 页码, 从 1 开始
     * @param size    每页条数
     * @param title   标题模糊匹配, 可空
     * @param status  状态精确匹配: DRAFT/PUBLISHED/OFFLINE, 可空
     * @return 活动 VO 分页结果, 按 id 倒序
     */
    Page<CampaignVO> pageQuery(long current, long size, String title, String status);

    /**
     * 门户公开分页(仅 PUBLISHED 状态)
     *
     * @param current 页码, 从 1 开始
     * @param size    每页条数
     * @return 已发布活动 VO 分页结果
     */
    Page<CampaignVO> publicPageQuery(long current, long size);

    /**
     * 门户公开详情(仅已发布可见, 浏览量 +1)
     *
     * @param id 活动ID
     * @return 活动详情
     * @throws BizException 活动不存在或未发布
     */
    ColCampaign publicDetail(Long id);

    /**
     * 创建征集活动(初始为草稿 DRAFT, 浏览量 0)
     *
     * @param campaign 活动信息, 标题必填
     * @throws BizException 标题为空
     */
    void createCampaign(ColCampaign campaign);

    /**
     * 更新征集活动(不允许通过本接口改状态/浏览量)
     *
     * @param campaign 活动信息, id 必填
     * @throws BizException 活动ID为空 / 活动不存在
     */
    void updateCampaign(ColCampaign campaign);

    /**
     * 状态切换 DRAFT/PUBLISHED/OFFLINE
     *
     * @param id     活动ID
     * @param status 目标状态
     * @throws BizException 状态非法 / 活动不存在
     */
    void updateStatus(Long id, String status);

    /**
     * 删除活动(已有投稿的活动禁止删除)
     *
     * @param id 活动ID
     * @throws BizException 活动不存在 / 已有投稿
     */
    void deleteCampaign(Long id);
}
