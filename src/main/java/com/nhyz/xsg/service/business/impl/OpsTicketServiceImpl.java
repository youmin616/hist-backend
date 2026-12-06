package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.OpsTicketActionDTO;
import com.nhyz.xsg.entity.po.OpsTicket;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.OpsTicketMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.OpsTicketService;
import com.nhyz.xsg.service.entity.OpsTicketEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 运维工单服务实现，所有流程时间和SLA标志均以服务端时间为准。 */
@Service
@RequiredArgsConstructor
public class OpsTicketServiceImpl extends ServiceImpl<OpsTicketMapper, OpsTicket> implements OpsTicketService {

    private static final Set<String> TICKET_TYPES = Set.of("FAULT", "CONSULT", "SUGGESTION");
    private static final DateTimeFormatter NO_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OpsTicketEventService eventService;
    private final SysUserMapper userMapper;

    @Override
    public Page<OpsTicket> pageQuery(long current, long size, String keyword, String ticketType,
                                     Integer ticketLevel, String status) {
        Page<OpsTicket> page = page(new Page<>(current, size), new LambdaQueryWrapper<OpsTicket>()
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(OpsTicket::getTicketNo, keyword.trim())
                        .or().like(OpsTicket::getTitle, keyword.trim())
                        .or().like(OpsTicket::getContactName, keyword.trim()))
                .eq(StringUtils.hasText(ticketType), OpsTicket::getTicketType, ticketType)
                .eq(ticketLevel != null, OpsTicket::getTicketLevel, ticketLevel)
                .eq(StringUtils.hasText(status), OpsTicket::getStatus, status)
                .orderByDesc(OpsTicket::getCreateTime)
                .orderByDesc(OpsTicket::getId));
        page.getRecords().forEach(this::applySlaFlags);
        fillCreatorNames(page.getRecords());
        return page;
    }

    @Override
    public OpsTicket getDetail(Long id) {
        OpsTicket ticket = getRequired(id);
        applySlaFlags(ticket);
        fillCreatorNames(List.of(ticket));
        return ticket;
    }

    @Override
    @Transactional
    public OpsTicket createTicket(OpsTicket ticket) {
        if (ticket == null) {
            throw new BizException("工单信息不能为空");
        }
        validateTicket(ticket);
        LocalDateTime now = LocalDateTime.now();
        ticket.setId(null);
        ticket.setTicketNo(generateTicketNo(now));
        ticket.setTitle(ticket.getTitle().trim());
        ticket.setTicketType(ticket.getTicketType().trim().toUpperCase());
        ticket.setDescription(ticket.getDescription().trim());
        ticket.setContactName(ticket.getContactName().trim());
        ticket.setContactPhone(trimToNull(ticket.getContactPhone()));
        ticket.setStatus(OpsTicket.STATUS_NEW);
        ticket.setCreatorId(SecurityUtil.getUserId());
        ticket.setCreateTime(now);
        ticket.setUpdateTime(now);
        ticket.setResponseTime(null);
        ticket.setSolutionTime(null);
        ticket.setResolveTime(null);
        ticket.setConfirmTime(null);
        applyDeadlines(ticket, now);
        save(ticket);
        eventService.record(ticket.getId(), "CREATE", "工单登记", "工单已登记，等待响应", null);
        return getDetail(ticket.getId());
    }

    @Override
    @Transactional
    public void respond(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireStatus(ticket, OpsTicket.STATUS_NEW);
        String description = requiredDescription(action, "请填写响应说明");
        LocalDateTime now = LocalDateTime.now();
        ticket.setResponseTime(now);
        ticket.setStatus(OpsTicket.STATUS_RESPONDED);
        ticket.setUpdateTime(now);
        updateById(ticket);
        eventService.record(id, "RESPONSE", "响应登记", description, fileId(action));
    }

    @Override
    @Transactional
    public void progress(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireAnyStatus(ticket, OpsTicket.STATUS_RESPONDED, OpsTicket.STATUS_PROCESSING);
        String description = optionalDescription(action);
        if (!StringUtils.hasText(description) && fileId(action) == null) {
            throw new BizException("请填写处理进度或上传过程附件");
        }
        ticket.setStatus(OpsTicket.STATUS_PROCESSING);
        ticket.setUpdateTime(LocalDateTime.now());
        updateById(ticket);
        eventService.record(id, "PROGRESS", "处理进度", description, fileId(action));
    }

    @Override
    @Transactional
    public void solution(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireAnyStatus(ticket, OpsTicket.STATUS_RESPONDED, OpsTicket.STATUS_PROCESSING);
        String description = requiredDescription(action, "请填写解决方案");
        LocalDateTime now = LocalDateTime.now();
        boolean firstSolution = ticket.getSolutionTime() == null;
        if (firstSolution) {
            ticket.setSolutionTime(now);
        }
        ticket.setStatus(OpsTicket.STATUS_PROCESSING);
        ticket.setUpdateTime(now);
        updateById(ticket);
        eventService.record(id, "SOLUTION", firstSolution ? "解决方案" : "方案补充", description, fileId(action));
    }

    @Override
    @Transactional
    public void resolve(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireStatus(ticket, OpsTicket.STATUS_PROCESSING);
        if (ticket.getSolutionTime() == null) {
            throw new BizException("请先登记解决方案，再提交解决结果");
        }
        String description = requiredDescription(action, "请填写解决结果");
        LocalDateTime now = LocalDateTime.now();
        ticket.setResolveTime(now);
        ticket.setStatus(OpsTicket.STATUS_PENDING_CONFIRM);
        ticket.setUpdateTime(now);
        updateById(ticket);
        eventService.record(id, "RESOLVE", "解决待确认", description, fileId(action));
    }

    @Override
    @Transactional
    public void confirm(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireStatus(ticket, OpsTicket.STATUS_PENDING_CONFIRM);
        LocalDateTime now = LocalDateTime.now();
        ticket.setConfirmTime(now);
        ticket.setStatus(OpsTicket.STATUS_DONE);
        ticket.setUpdateTime(now);
        updateById(ticket);
        eventService.record(id, "CONFIRM", "确认完成", defaultDescription(action, "管理员确认工单已完成"), fileId(action));
    }

    @Override
    @Transactional
    public void archive(Long id, OpsTicketActionDTO action) {
        OpsTicket ticket = getRequired(id);
        requireStatus(ticket, OpsTicket.STATUS_DONE);
        ticket.setStatus(OpsTicket.STATUS_ARCHIVED);
        ticket.setUpdateTime(LocalDateTime.now());
        updateById(ticket);
        eventService.record(id, "ARCHIVE", "工单归档", defaultDescription(action, "工单已归档"), fileId(action));
    }

    private OpsTicket getRequired(Long id) {
        OpsTicket ticket = id == null ? null : getById(id);
        if (ticket == null) {
            throw new BizException("工单不存在");
        }
        return ticket;
    }

    private void validateTicket(OpsTicket ticket) {
        if (!StringUtils.hasText(ticket.getTitle()) || ticket.getTitle().trim().length() > 100) {
            throw new BizException("工单标题必填且不能超过100个字符");
        }
        String type = ticket.getTicketType() == null ? "" : ticket.getTicketType().trim().toUpperCase();
        if (!TICKET_TYPES.contains(type)) {
            throw new BizException("工单类型仅支持故障、咨询或建议");
        }
        if (ticket.getTicketLevel() == null || ticket.getTicketLevel() < 1 || ticket.getTicketLevel() > 4) {
            throw new BizException("工单等级必须为1至4级");
        }
        if (!StringUtils.hasText(ticket.getDescription()) || ticket.getDescription().trim().length() > 2000) {
            throw new BizException("工单描述必填且不能超过2000个字符");
        }
        if (!StringUtils.hasText(ticket.getContactName()) || ticket.getContactName().trim().length() > 50) {
            throw new BizException("联系人必填且不能超过50个字符");
        }
        if (ticket.getContactPhone() != null && ticket.getContactPhone().trim().length() > 50) {
            throw new BizException("联系方式不能超过50个字符");
        }
    }

    private void applyDeadlines(OpsTicket ticket, LocalDateTime createdAt) {
        ticket.setResponseDeadline(null);
        ticket.setRepairDeadline(null);
        ticket.setSolutionDeadline(null);
        switch (ticket.getTicketLevel()) {
            case 1 -> {
                ticket.setResponseDeadline(createdAt.plusHours(1));
                ticket.setRepairDeadline(createdAt.plusHours(8));
            }
            case 2 -> {
                ticket.setResponseDeadline(createdAt.plusHours(2));
                ticket.setRepairDeadline(createdAt.plusHours(12));
            }
            case 3 -> {
                ticket.setResponseDeadline(createdAt.plusHours(4));
                ticket.setSolutionDeadline(createdAt.plusHours(24));
                ticket.setRepairDeadline(plusWorkingDays(createdAt, 3));
            }
            case 4 -> {
                // 4级只承诺工作时段及时登记反馈，不生成虚构的量化截止时间。
            }
            default -> throw new BizException("不支持的工单等级");
        }
    }

    /** 工作日按周一至周五计算；未配置法定节假日历，因此不额外推算节假日。 */
    private LocalDateTime plusWorkingDays(LocalDateTime from, int days) {
        LocalDateTime result = from;
        int added = 0;
        while (added < days) {
            result = result.plusDays(1);
            DayOfWeek day = result.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                added++;
            }
        }
        return result;
    }

    private void applySlaFlags(OpsTicket ticket) {
        LocalDateTime now = LocalDateTime.now();
        ticket.setResponseOverdue(isOverdue(ticket.getResponseDeadline(), ticket.getResponseTime(), now));
        ticket.setRepairOverdue(isOverdue(ticket.getRepairDeadline(), ticket.getResolveTime(), now));
        ticket.setSolutionOverdue(isOverdue(ticket.getSolutionDeadline(), ticket.getSolutionTime(), now));
        ticket.setSlaOverdue(Boolean.TRUE.equals(ticket.getResponseOverdue())
                || Boolean.TRUE.equals(ticket.getRepairOverdue())
                || Boolean.TRUE.equals(ticket.getSolutionOverdue()));
    }

    /** 已完成事项按实际完成时间判定；未完成事项按当前时间判定，历史超时不会因后续补录而消失。 */
    private boolean isOverdue(LocalDateTime deadline, LocalDateTime actualTime, LocalDateTime now) {
        return deadline != null && (actualTime == null ? now.isAfter(deadline) : actualTime.isAfter(deadline));
    }

    private void fillCreatorNames(List<OpsTicket> tickets) {
        List<Long> userIds = tickets.stream().map(OpsTicket::getCreatorId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, SysUser> users = userIds.isEmpty() ? Map.of() : userMapper.selectBatchIds(userIds)
                .stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));
        tickets.forEach(ticket -> {
            SysUser user = ticket.getCreatorId() == null ? null : users.get(ticket.getCreatorId());
            ticket.setCreatorName(user == null ? "系统" : user.getNickname());
        });
    }

    private String generateTicketNo(LocalDateTime now) {
        return "OPS-" + NO_TIME_FORMAT.format(now) + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private void requireStatus(OpsTicket ticket, String expected) {
        if (!expected.equals(ticket.getStatus())) {
            throw new BizException("当前工单状态不允许执行该操作");
        }
    }

    private void requireAnyStatus(OpsTicket ticket, String... statuses) {
        if (!Set.of(statuses).contains(ticket.getStatus())) {
            throw new BizException("当前工单状态不允许执行该操作");
        }
    }

    private String requiredDescription(OpsTicketActionDTO action, String message) {
        String description = optionalDescription(action);
        if (!StringUtils.hasText(description)) {
            throw new BizException(message);
        }
        return description;
    }

    private String optionalDescription(OpsTicketActionDTO action) {
        if (action == null || action.getDescription() == null) {
            return null;
        }
        String description = action.getDescription().trim();
        if (description.length() > 2000) {
            throw new BizException("事件说明不能超过2000个字符");
        }
        return description;
    }

    private String defaultDescription(OpsTicketActionDTO action, String defaultValue) {
        String description = optionalDescription(action);
        return StringUtils.hasText(description) ? description : defaultValue;
    }

    private Long fileId(OpsTicketActionDTO action) {
        return action == null ? null : action.getFileId();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
