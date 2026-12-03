package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmOutlineReview;
import com.nhyz.xsg.entity.vo.OutlineReviewVO;

import java.util.List;

/**
 * 纲要评审意见服务接口
 */
public interface PmOutlineReviewService extends IService<PmOutlineReview> {

    /**
     * 按纲要查询评审意见(回填评审人昵称, 时间倒序)
     */
    List<OutlineReviewVO> listByOutline(Long outlineId);

    /**
     * 提交评审意见(reviewer=当前登录用户)
     *
     * @param outlineId 纲要ID
     * @param opinion   评审意见
     * @param result    结论: APPROVE/REJECT/COMMENT
     * @throws BizException 纲要不存在或结论非法时抛出
     */
    void addReview(Long outlineId, String opinion, String result);
}
