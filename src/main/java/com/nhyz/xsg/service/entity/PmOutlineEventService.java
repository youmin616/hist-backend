package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineEvent;

import java.util.List;

/** 方案设计全过程事件记录与查询。 */
public interface PmOutlineEventService extends IService<PmOutlineEvent> {
    /** 在现有业务事务中写入事件，操作人取当前登录用户。 */
    void record(PmOutlineDoc doc, String eventType, String title, String description);
    /** 查询指定版本的完整事件台账，仅项目成员可读。 */
    List<PmOutlineEvent> listByOutline(Long outlineId);
}
