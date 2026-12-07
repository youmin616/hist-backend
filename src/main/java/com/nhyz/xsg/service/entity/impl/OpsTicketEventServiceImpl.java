package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.OpsTicketEvent;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.OpsTicketEventMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.OpsTicketEventService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 工单事件时间线实现。 */
@Service
@RequiredArgsConstructor
public class OpsTicketEventServiceImpl extends ServiceImpl<OpsTicketEventMapper, OpsTicketEvent>
        implements OpsTicketEventService {

    private final SysUserMapper userMapper;
    private final SysFileMapper fileMapper;

    @Override
    public void record(
            Long ticketId, String eventType, String title, String description, Long fileId) {
        if (fileId != null && fileMapper.selectById(fileId) == null) {
            throw new BizException("事件附件不存在");
        }
        OpsTicketEvent event = new OpsTicketEvent();
        event.setTicketId(ticketId);
        event.setEventType(eventType);
        event.setTitle(title);
        event.setDescription(description);
        event.setFileId(fileId);
        event.setOperatorId(SecurityUtil.getUserId());
        event.setCreateTime(LocalDateTime.now());
        save(event);
    }

    @Override
    public List<OpsTicketEvent> listByTicket(Long ticketId) {
        List<OpsTicketEvent> events = baseMapper.selectByTicketIdOrderByTime(ticketId);
        if (events.isEmpty()) {
            return events;
        }
        List<Long> userIds =
                events.stream()
                        .map(OpsTicketEvent::getOperatorId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> users =
                userIds.isEmpty()
                        ? Map.of()
                        : userMapper.selectBatchIds(userIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        List<Long> fileIds =
                events.stream()
                        .map(OpsTicketEvent::getFileId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysFile> files =
                fileIds.isEmpty()
                        ? Map.of()
                        : fileMapper.selectBatchIds(fileIds).stream()
                                .collect(Collectors.toMap(SysFile::getId, Function.identity()));
        events.forEach(
                event -> {
                    SysUser user =
                            event.getOperatorId() == null ? null : users.get(event.getOperatorId());
                    event.setOperatorName(user == null ? "系统" : user.getNickname());
                    SysFile file = event.getFileId() == null ? null : files.get(event.getFileId());
                    if (file != null) {
                        event.setFileName(file.getOriginalName());
                        event.setFileUrl(file.getFileUrl());
                    }
                });
        return events;
    }
}
