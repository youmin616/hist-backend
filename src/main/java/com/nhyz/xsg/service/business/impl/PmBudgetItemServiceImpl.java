package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.PmBudgetFile;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.mapper.PmBudgetFileMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmBudgetItemService;
import com.nhyz.xsg.entity.vo.BudgetStatsVO;
import com.nhyz.xsg.entity.vo.BudgetTreeNodeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目预算科目服务实现
 * <p>科目按 parentId 组成最多两级的树; 删除前校验子科目与关联预算文件;
 * 费用登记直接累加 usedAmount 允许超支, 超支科目在 stats 中单独列出</p>
 */
@Service
@RequiredArgsConstructor
public class PmBudgetItemServiceImpl extends ServiceImpl<PmBudgetItemMapper, PmBudgetItem>
        implements PmBudgetItemService {

    private final PmBudgetFileMapper budgetFileMapper;
    private final PmProjectMapper projectMapper;
    private final PmProjectMemberMapper memberMapper;

    /** 预算写权限: ADMIN 或该项目总负责人可写; 预算审批通过后锁定编辑(普通成员/只读角色仅可查看) */
    private void checkWritePermission(Long projectId) {
        PmProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        if ("APPROVED".equals(project.getBudgetStatus())) {
            throw new BizException("预算已审批通过并锁定，如需修改请由管理员退回");
        }
        if (SecurityUtil.hasRole("ADMIN")) {
            return;
        }
        Long uid = SecurityUtil.getUserId();
        Long count = memberMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId)
                .eq(PmProjectMember::getUserId, uid)
                .eq(PmProjectMember::getDuty, "DIRECTOR"));
        if (count == null || count == 0) {
            throw new BizException(403, "预算仅项目负责人或管理员可编辑，普通成员仅可查看");
        }
    }

    @Override
    public List<BudgetTreeNodeVO> tree(Long projectId) {
        List<PmBudgetItem> items = list(new LambdaQueryWrapper<PmBudgetItem>()
                .eq(PmBudgetItem::getProjectId, projectId)
                .orderByAsc(PmBudgetItem::getSort)
                .orderByAsc(PmBudgetItem::getId));
        List<BudgetTreeNodeVO> nodes = items.stream().map(item -> {
            BudgetTreeNodeVO node = new BudgetTreeNodeVO();
            BeanUtils.copyProperties(item, node);
            return node;
        }).toList();
        Map<Long, List<BudgetTreeNodeVO>> byParent = nodes.stream()
                .filter(n -> n.getParentId() != null)
                .collect(Collectors.groupingBy(BudgetTreeNodeVO::getParentId));
        List<BudgetTreeNodeVO> roots = new ArrayList<>();
        for (BudgetTreeNodeVO node : nodes) {
            if (node.getParentId() == null) {
                roots.add(node);
            } else {
                // 父节点挂载(支持多级, 业务上约定两级); 父节点找不到(脏数据)时提升为根节点兜底
                nodes.stream().filter(p -> p.getId().equals(node.getParentId())).findFirst()
                        .ifPresentOrElse(p -> p.getChildren().add(node), () -> roots.add(node));
            }
        }
        return roots;
    }

    @Override
    public void createItem(PmBudgetItem item) {
        if (item.getProjectId() == null) {
            throw new BizException("项目ID不能为空");
        }
        checkWritePermission(item.getProjectId());
        if (!StringUtils.hasText(item.getItemName())) {
            throw new BizException("科目名称不能为空");
        }
        if (item.getParentId() != null) {
            PmBudgetItem parent = getById(item.getParentId());
            if (parent == null) {
                throw new BizException("父科目不存在");
            }
            // 父科目还有上级就说明要建第三级, 拒绝
            if (parent.getParentId() != null) {
                throw new BizException("预算科目最多支持两级");
            }
        }
        item.setId(null);
        if (item.getAmount() == null) {
            item.setAmount(BigDecimal.ZERO);
        }
        item.setUsedAmount(BigDecimal.ZERO);
        item.setReservedAmount(BigDecimal.ZERO);
        if (item.getSort() == null) {
            item.setSort(0);
        }
        save(item);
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
        if (item.getParentId() != null && item.getParentId().equals(item.getId())) {
            throw new BizException("父科目不能是自己");
        }
        updateById(item);
    }

    @Override
    public void deleteItem(Long id) {
        PmBudgetItem item = getById(id);
        if (item == null) {
            throw new BizException("科目不存在");
        }
        checkWritePermission(item.getProjectId());
        Long children = count(new LambdaQueryWrapper<PmBudgetItem>().eq(PmBudgetItem::getParentId, id));
        if (children != null && children > 0) {
            throw new BizException("存在子科目, 禁止删除");
        }
        Long files = budgetFileMapper.selectCount(
                new LambdaQueryWrapper<PmBudgetFile>().eq(PmBudgetFile::getItemId, id));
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
    public BudgetStatsVO stats(Long projectId) {
        BudgetStatsVO vo = new BudgetStatsVO();
        PmProject project = projectMapper.selectById(projectId);
        BigDecimal budgetTotal = project != null && project.getBudgetTotal() != null
                ? project.getBudgetTotal() : BigDecimal.ZERO;

        List<PmBudgetItem> items = list(new LambdaQueryWrapper<PmBudgetItem>()
                .eq(PmBudgetItem::getProjectId, projectId));

        // 科目预算合计只取一级科目(parentId 为空), 子科目金额视为父科目的细分, 避免重复计数
        BigDecimal totalAmount = items.stream()
                .filter(i -> i.getParentId() == null)
                .map(i -> i.getAmount() == null ? BigDecimal.ZERO : i.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal usedTotal = items.stream()
                .map(i -> i.getUsedAmount() == null ? BigDecimal.ZERO : i.getUsedAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal reservedTotal = items.stream()
                .map(i -> i.getReservedAmount() == null ? BigDecimal.ZERO : i.getReservedAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        vo.setBudgetTotal(budgetTotal);
        vo.setTotalAmount(totalAmount);
        vo.setUsedTotal(usedTotal);
        vo.setReservedTotal(reservedTotal);
        vo.setRemaining(budgetTotal.subtract(usedTotal));
        // 使用百分比: 总预算为 0 时直接给 0, 避免除零; 四舍五入取整
        vo.setUsedPercent(budgetTotal.compareTo(BigDecimal.ZERO) == 0 ? 0
                : usedTotal.multiply(BigDecimal.valueOf(100))
                        .divide(budgetTotal, 0, RoundingMode.HALF_UP).intValue());

        // 超支科目清单(已用 > 预算), 用于预警展示
        List<BudgetStatsVO.OverBudgetItem> overItems = items.stream()
                .filter(i -> {
                    BigDecimal amount = i.getAmount() == null ? BigDecimal.ZERO : i.getAmount();
                    BigDecimal used = i.getUsedAmount() == null ? BigDecimal.ZERO : i.getUsedAmount();
                    return used.compareTo(amount) > 0;
                })
                .map(i -> {
                    BudgetStatsVO.OverBudgetItem o = new BudgetStatsVO.OverBudgetItem();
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
