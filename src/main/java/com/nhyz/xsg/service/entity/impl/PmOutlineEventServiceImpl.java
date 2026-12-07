package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineEvent;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmOutlineEventMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmAccessService;
import com.nhyz.xsg.service.entity.PmOutlineEventService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 方案事件台账实现，记录与主业务保持同一事务。 */
@Service
@RequiredArgsConstructor
public class PmOutlineEventServiceImpl extends ServiceImpl<PmOutlineEventMapper, PmOutlineEvent>
        implements PmOutlineEventService {

    private final PmOutlineDocMapper outlineDocMapper;
    private final SysUserMapper userMapper;
    private final PmAccessService accessService;

    @Override
    public void record(PmOutlineDoc doc, String eventType, String title, String description) {
        PmOutlineEvent event = new PmOutlineEvent();
        event.setOutlineId(doc.getId());
        event.setProjectId(doc.getProjectId());
        event.setEventType(eventType);
        event.setTitle(title);
        event.setDescription(description);
        event.setOperatorId(SecurityUtil.getUserId());
        save(event);
    }

    @Override
    public List<PmOutlineEvent> listByOutline(Long outlineId) {
        PmOutlineDoc doc = outlineDocMapper.selectById(outlineId);
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requireMember(doc.getProjectId());
        List<PmOutlineEvent> events = baseMapper.selectByOutlineId(outlineId);
        if (events.isEmpty()) {
            return List.of();
        }
        List<Long> userIds =
                events.stream()
                        .map(PmOutlineEvent::getOperatorId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> users =
                userIds.isEmpty()
                        ? Map.of()
                        : userMapper.selectBatchIds(userIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        events.forEach(
                e -> {
                    SysUser user = e.getOperatorId() == null ? null : users.get(e.getOperatorId());
                    e.setOperatorName(user == null ? "系统" : user.getNickname());
                });
        return events;
    }
}
