package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.vo.BudgetStatsVO;
import com.nhyz.xsg.entity.vo.BudgetTreeNodeVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 项目预算科目服务接口: 三级科目树维护、费用登记与预算统计
 */
public interface PmBudgetItemService extends IService<PmBudgetItem> {

    /**
     * 科目树
     *
     * @param projectId 项目ID
     * @return 科目树(按 sort 排序, parentId 为空者为根节点)
     */
    List<BudgetTreeNodeVO> tree(Long projectId);

    /**
     * 新增科目(最多三级, 金额默认 0)
     *
     * @param item 科目信息
     * @throws BizException 项目ID/名称为空、父科目不存在或超过三级时抛出
     */
    Long createItem(PmBudgetItem item);

    /**
     * 更新科目
     *
     * @param item 科目信息(须含ID)
     * @throws BizException ID为空、科目不存在或父科目设为自身时抛出
     */
    void updateItem(PmBudgetItem item);

    /**
     * 删除(有子科目或关联预算文件禁止)
     *
     * @param id 科目ID
     * @throws BizException 科目不存在、存在子科目或关联预算文件时抛出
     */
    void deleteItem(Long id);

    /**
     * 登记费用使用(允许超支)
     *
     * @param id     科目ID
     * @param amount 本次使用金额(须大于0)
     * @throws BizException 金额非正或科目不存在时抛出
     */
    void use(Long id, BigDecimal amount);

    /** 调整项目整体预算，需本项目 BUDGET 权限。 */
    void updateBudgetTotal(Long projectId, BigDecimal amount);

    /** 预留科目金额，不能超过扣除已用后的可用额度。 */
    void reserve(Long id, BigDecimal amount);

    /** 释放已预留金额。 */
    void release(Long id, BigDecimal amount);

    /** 单个科目提交审核，需 BUDGET 权限。 */
    void submitReview(Long id);

    /** 单个科目审核，需 REVIEW 权限；退回必须填写意见。 */
    void reviewItem(Long id, boolean approved, String remark);

    /** 查询项目内待审核科目，包含提交人和项目信息。 */
    java.util.List<com.nhyz.xsg.entity.vo.BudgetItemReviewVO> pendingReview(Long projectId);

    /**
     * 预算统计
     *
     * @param projectId 项目ID
     * @return 统计(总预算/科目合计/已用/预留/剩余/使用百分比/超支科目列表)
     */
    BudgetStatsVO stats(Long projectId);
}
