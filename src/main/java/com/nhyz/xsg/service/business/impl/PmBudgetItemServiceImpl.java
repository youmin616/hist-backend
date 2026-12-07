package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.BudgetItemReviewVO;
import com.nhyz.xsg.entity.vo.BudgetStatsVO;
import com.nhyz.xsg.entity.vo.BudgetTreeNodeVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmBudgetFileMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.service.business.PmBudgetItemService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 项目预算科目服务实现。
 *
 * <p>科目按 parentId 组成三级树（一级分项、二级分项、明细科目）；删除前校验子科目与关联预算文件； 费用登记直接累加 usedAmount 并允许超支，超支科目在统计结果中单独列出。
 */
@Service
@RequiredArgsConstructor
public class PmBudgetItemServiceImpl extends ServiceImpl<PmBudgetItemMapper, PmBudgetItem>
        implements PmBudgetItemService {

    private static final int MAX_ITEM_LEVEL = 3;

    private final PmBudgetFileMapper budgetFileMapper;
    private final PmProjectMapper projectMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;
    private final com.nhyz.xsg.mapper.SysUserMapper sysUserMapper;

    /** 预算写权限只判断本项目 BUDGET 权限；审核锁定按单个科目处理。 */
    private void checkWritePermission(Long projectId) {
        accessService.requirePermission(projectId, "BUDGET");
    }

    @Override
    public List<BudgetTreeNodeVO> tree(Long projectId) {
        accessService.requireMember(projectId);
        List<PmBudgetItem> items = baseMapper.selectTreeByProjectId(projectId);
        List<BudgetTreeNodeVO> nodes =
                items.stream()
                        .map(
                                item -> {
                                    BudgetTreeNodeVO node = new BudgetTreeNodeVO();
                                    BeanUtils.copyProperties(item, node);
                                    return node;
                                })
                        .toList();
        List<BudgetTreeNodeVO> roots = new ArrayList<>();
        for (BudgetTreeNodeVO node : nodes) {
            if (node.getParentId() == null) {
                roots.add(node);
            } else {
                // 按父节点挂载三级科目；父节点找不到（脏数据）时提升为根节点兜底。
                nodes.stream()
                        .filter(p -> p.getId().equals(node.getParentId()))
                        .findFirst()
                        .ifPresentOrElse(p -> p.getChildren().add(node), () -> roots.add(node));
            }
        }
        return roots;
    }

    @Override
    public Long createItem(PmBudgetItem item) {
        if (item.getProjectId() == null) {
            throw new BizException("项目ID不能为空");
        }
        checkWritePermission(item.getProjectId());
        if (!StringUtils.hasText(item.getItemName())) {
            throw new BizException("科目名称不能为空");
        }
        validateParent(item.getProjectId(), null, item.getParentId());
        item.setId(null);
        if (item.getAmount() == null) {
            item.setAmount(BigDecimal.ZERO);
        }
        item.setUsedAmount(BigDecimal.ZERO);
        if (item.getReservedAmount() == null) {
            item.setReservedAmount(BigDecimal.ZERO);
        }
        validateAmounts(item, null);
        item.setReviewStatus("DRAFT");
        if (item.getSort() == null) {
            item.setSort(0);
        }
        save(item);
        return item.getId();
    }

    @Override
    public void updateItem(PmBudgetItem item) {
        if (item.getId() == null) {
            throw new BizException("科目ID不能为空");
        }
        PmBudgetItem exist = getById(item.getId());
        if (exist == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(exist.getProjectId());
        if (List.of("PENDING", "APPROVED").contains(exist.getReviewStatus())) {
            throw new BizException("审核中或已通过的科目不能直接修改，请先退回或另建科目");
        }
        item.setProjectId(exist.getProjectId());
        validateParent(exist.getProjectId(), item.getId(), item.getParentId());
        validateAmounts(item, exist);
        updateById(item);
    }

    /** 校验父级归属、三级深度和祖先环，避免跨项目挂载或把科目移动到自己的后代下。 */
    private void validateParent(Long projectId, Long itemId, Long parentId) {
        if (parentId == null) {
            return;
        }
        PmBudgetItem parent = getById(parentId);
        Set<Long> visited = new HashSet<>();
        int parentLevel = 1;
        while (parent != null) {
            if (!projectId.equals(parent.getProjectId())) {
                throw new BizException("父科目不存在或不属于当前项目");
            }
            if (parent.getId().equals(itemId)) {
                throw new BizException("父科目不能是自己或自己的下级科目");
            }
            if (!visited.add(parent.getId())) {
                throw new BizException("预算科目层级存在循环，请联系管理员处理");
            }
            if (parentLevel >= MAX_ITEM_LEVEL) {
                throw new BizException("预算科目最多支持三级：一级分项、二级分项、明细科目");
            }
            if (parent.getParentId() == null) {
                break;
            }
            parent = getById(parent.getParentId());
            parentLevel++;
        }
        if (parent == null) {
            throw new BizException("父科目不存在");
        }
    }

    /** 备用金额可直接在科目中录入，但不能为负或挤占已使用金额。 */
    private void validateAmounts(PmBudgetItem item, PmBudgetItem exist) {
        BigDecimal amount =
                item.getAmount() != null
                        ? item.getAmount()
                        : exist == null ? BigDecimal.ZERO : valueOrZero(exist.getAmount());
        BigDecimal reserved =
                item.getReservedAmount() != null
                        ? item.getReservedAmount()
                        : exist == null ? BigDecimal.ZERO : valueOrZero(exist.getReservedAmount());
        BigDecimal used = exist == null ? BigDecimal.ZERO : valueOrZero(exist.getUsedAmount());
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("预算金额不能小于0");
        }
        if (reserved.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("备用金额不能小于0");
        }
        if (reserved.compareTo(amount.subtract(used)) > 0) {
            throw new BizException("备用金额不能超过扣除已用后的可用额度 " + amount.subtract(used));
        }
    }

    @Override
    public void deleteItem(Long id) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(item.getProjectId());
        if (List.of("PENDING", "APPROVED").contains(item.getReviewStatus())) {
            throw new BizException("审核中或已通过的科目不能删除");
        }
        Long children = baseMapper.countByParentId(id);
        if (children != null && children > 0) {
            throw new BizException("存在子科目, 禁止删除");
        }
        Long files = budgetFileMapper.countByItemId(id);
        if (files != null && files > 0) {
            throw new BizException("存在关联预算文件, 禁止删除");
        }
        removeById(id);
    }

    @Override
    public void use(Long id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("金额必须大于0");
        }
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(item.getProjectId());
        BigDecimal used = item.getUsedAmount() == null ? BigDecimal.ZERO : item.getUsedAmount();
        item.setUsedAmount(used.add(amount));
        updateById(item);
    }

    @Override
    public void submitReview(Long id) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("预算科目不存在");
        }
        checkWritePermission(item.getProjectId());
        if (!List.of("DRAFT", "REJECTED").contains(item.getReviewStatus())) {
            throw new BizException("仅待提交或已退回的科目可提交审核");
        }
        if (item.getAmount() == null || item.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("预算金额必须大于0才能提交审核");
        }
        item.setReviewStatus("PENDING");
        item.setSubmitterId(com.nhyz.xsg.security.SecurityUtil.getUserId());
        item.setSubmitTime(java.time.LocalDateTime.now());
        item.setReviewRemark(null);
        item.setReviewerId(null);
        item.setReviewTime(null);
        updateById(item);
    }

    @Override
    public void reviewItem(Long id, boolean approved, String remark) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("预算科目不存在");
        }
        if (!"PENDING".equals(item.getReviewStatus())) {
            throw new BizException("该科目当前不在审核中");
        }
        if (!approved && !StringUtils.hasText(remark)) {
            throw new BizException("退回时必须填写审核意见");
        }
        accessService.requirePermission(item.getProjectId(), "REVIEW");
        item.setReviewStatus(approved ? "APPROVED" : "REJECTED");
        item.setReviewRemark(remark);
        item.setReviewerId(com.nhyz.xsg.security.SecurityUtil.getUserId());
        item.setReviewTime(java.time.LocalDateTime.now());
        updateById(item);
    }

    @Override
    public List<BudgetItemReviewVO> pendingReview(Long projectId) {
        accessService.requirePermission(projectId, "REVIEW");
        PmProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        List<PmBudgetItem> items = baseMapper.selectPendingByProjectId(projectId);
        List<Long> userIds =
                items.stream()
                        .flatMap(
                                i ->
                                        java.util.stream.Stream.of(
                                                i.getSubmitterId(), i.getReviewerId()))
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> users =
                userIds.isEmpty()
                        ? Map.of()
                        : sysUserMapper.selectBatchIds(userIds).stream()
                                .collect(
                                        Collectors.toMap(
                                                SysUser::getId,
                                                java.util.function.Function.identity()));
        return items.stream()
                .map(
                        item -> {
                            BudgetItemReviewVO vo = new BudgetItemReviewVO();
                            BeanUtils.copyProperties(item, vo);
                            vo.setProjectName(project.getName());
                            SysUser submitter =
                                    item.getSubmitterId() == null
                                            ? null
                                            : users.get(item.getSubmitterId());
                            SysUser reviewer =
                                    item.getReviewerId() == null
                                            ? null
                                            : users.get(item.getReviewerId());
                            vo.setSubmitterName(submitter == null ? null : submitter.getNickname());
                            vo.setReviewerName(reviewer == null ? null : reviewer.getNickname());
                            return vo;
                        })
                .toList();
    }

    @Override
    public void updateBudgetTotal(Long projectId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("整体预算不能小于0");
        }
        accessService.requirePermission(projectId, "BUDGET");
        PmProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        if ("APPROVED".equals(project.getBudgetStatus())) {
            throw new BizException("预算已审批通过，不能修改整体预算");
        }
        project.setBudgetTotal(amount);
        projectMapper.updateById(project);
    }

    @Override
    public void reserve(Long id, BigDecimal amount) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(item.getProjectId());
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("预留金额必须大于0");
        }
        BigDecimal used = valueOrZero(item.getUsedAmount());
        BigDecimal reserved = valueOrZero(item.getReservedAmount());
        BigDecimal available = valueOrZero(item.getAmount()).subtract(used).subtract(reserved);
        if (available.compareTo(amount) < 0) {
            throw new BizException("预留金额不能超过当前可用额度 " + available);
        }
        item.setReservedAmount(reserved.add(amount));
        updateById(item);
    }

    @Override
    public void release(Long id, BigDecimal amount) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(item.getProjectId());
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("释放金额必须大于0");
        }
        BigDecimal reserved = valueOrZero(item.getReservedAmount());
        if (reserved.compareTo(amount) < 0) {
            throw new BizException("释放金额不能超过已预留金额");
        }
        item.setReservedAmount(reserved.subtract(amount));
        updateById(item);
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    @Override
    public BudgetStatsVO stats(Long projectId) {
        accessService.requireMember(projectId);
        BudgetStatsVO vo = new BudgetStatsVO();
        PmProject project = projectMapper.selectById(projectId);
        BigDecimal budgetTotal =
                project != null && project.getBudgetTotal() != null
                        ? project.getBudgetTotal()
                        : BigDecimal.ZERO;

        List<PmBudgetItem> items = baseMapper.selectByProjectId(projectId);

        // 科目预算合计只取一级科目(parentId 为空), 子科目金额视为父科目的细分, 避免重复计数
        BigDecimal totalAmount =
                items.stream()
                        .filter(i -> i.getParentId() == null)
                        .map(i -> i.getAmount() == null ? BigDecimal.ZERO : i.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal usedTotal =
                items.stream()
                        .map(i -> i.getUsedAmount() == null ? BigDecimal.ZERO : i.getUsedAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal reservedTotal =
                items.stream()
                        .map(
                                i ->
                                        i.getReservedAmount() == null
                                                ? BigDecimal.ZERO
                                                : i.getReservedAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        vo.setBudgetTotal(budgetTotal);
        vo.setTotalAmount(totalAmount);
        vo.setUsedTotal(usedTotal);
        vo.setReservedTotal(reservedTotal);
        vo.setRemaining(budgetTotal.subtract(usedTotal));
        vo.setAvailableTotal(budgetTotal.subtract(usedTotal).subtract(reservedTotal));
        // 使用百分比: 总预算为 0 时直接给 0, 避免除零; 四舍五入取整
        vo.setUsedPercent(
                budgetTotal.compareTo(BigDecimal.ZERO) == 0
                        ? 0
                        : usedTotal
                                .multiply(BigDecimal.valueOf(100))
                                .divide(budgetTotal, 0, RoundingMode.HALF_UP)
                                .intValue());

        // 超支科目清单(已用 > 预算), 用于预警展示
        List<BudgetStatsVO.OverBudgetItem> overItems =
                items.stream()
                        .filter(
                                i -> {
                                    BigDecimal amount =
                                            i.getAmount() == null ? BigDecimal.ZERO : i.getAmount();
                                    BigDecimal used =
                                            i.getUsedAmount() == null
                                                    ? BigDecimal.ZERO
                                                    : i.getUsedAmount();
                                    return used.compareTo(amount) > 0;
                                })
                        .map(
                                i -> {
                                    BudgetStatsVO.OverBudgetItem o =
                                            new BudgetStatsVO.OverBudgetItem();
                                    o.setId(i.getId());
                                    o.setItemName(i.getItemName());
                                    o.setAmount(i.getAmount());
                                    o.setUsedAmount(i.getUsedAmount());
                                    return o;
                                })
                        .toList();
        vo.setOverBudgetItems(overItems);
        return vo;
    }
}
