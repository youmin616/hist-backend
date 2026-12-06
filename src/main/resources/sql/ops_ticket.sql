-- =====================================================================
-- 运维工单独立增量脚本（MySQL 8 / utf8mb4 / InnoDB）
-- 仅建表，不插入工单、响应或处理记录；可重复执行。
-- =====================================================================

CREATE TABLE IF NOT EXISTS ops_ticket (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    ticket_no         VARCHAR(40)  NOT NULL COMMENT '工单编号，服务端生成',
    title             VARCHAR(100) NOT NULL COMMENT '工单标题',
    ticket_type       VARCHAR(20)  NOT NULL COMMENT '类型：FAULT故障/CONSULT咨询/SUGGESTION建议',
    ticket_level      TINYINT      NOT NULL COMMENT '等级：1-4，1级最高',
    description       TEXT         NOT NULL COMMENT '问题或需求描述',
    contact_name      VARCHAR(50)  NOT NULL COMMENT '联系人',
    contact_phone     VARCHAR(50)  DEFAULT NULL COMMENT '联系方式',
    status            VARCHAR(32)  NOT NULL DEFAULT 'NEW' COMMENT 'NEW登记/RESPONDED已响应/PROCESSING处理中/PENDING_CONFIRM待确认/DONE完成/ARCHIVED归档',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登记时间',
    response_time     DATETIME     DEFAULT NULL COMMENT '首次响应时间',
    solution_time     DATETIME     DEFAULT NULL COMMENT '首次方案登记时间',
    resolve_time      DATETIME     DEFAULT NULL COMMENT '解决提交时间',
    confirm_time      DATETIME     DEFAULT NULL COMMENT '管理员确认完成时间',
    response_deadline DATETIME     DEFAULT NULL COMMENT '响应截止时间',
    repair_deadline   DATETIME     DEFAULT NULL COMMENT '修复/恢复截止时间，3级为3个工作日',
    solution_deadline DATETIME     DEFAULT NULL COMMENT '方案截止时间',
    creator_id        BIGINT       NOT NULL COMMENT '登记人ID(sys_user)',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ops_ticket_no (ticket_no),
    KEY idx_ops_ticket_status (status),
    KEY idx_ops_ticket_level (ticket_level),
    KEY idx_ops_ticket_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '运维工单';

CREATE TABLE IF NOT EXISTS ops_ticket_event (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    ticket_id   BIGINT       NOT NULL COMMENT '工单ID(ops_ticket)',
    event_type  VARCHAR(32)  NOT NULL COMMENT 'CREATE/RESPONSE/PROGRESS/SOLUTION/RESOLVE/CONFIRM/ARCHIVE',
    title       VARCHAR(64)  NOT NULL COMMENT '事件标题',
    description TEXT         DEFAULT NULL COMMENT '事件说明',
    file_id     BIGINT       DEFAULT NULL COMMENT '可选附件ID(sys_file)',
    operator_id BIGINT       DEFAULT NULL COMMENT '操作人ID(sys_user)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '事件时间',
    PRIMARY KEY (id),
    KEY idx_ops_event_ticket_time (ticket_id, create_time, id),
    KEY idx_ops_event_file (file_id),
    KEY idx_ops_event_operator (operator_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '运维工单事件时间线';

-- SLA规则（仅说明，不生成虚假业务时间）：
-- 1级：1小时响应、4小时现场（规则展示）、8小时恢复；
-- 2级：2小时响应、12小时修复；
-- 3级：4小时响应、24小时方案、3个工作日修复（后端按排除周六周日计算）；
-- 4级：工作时段及时登记反馈，不设置虚构的量化截止时间；
-- 全平台仅展示“24个月服务期、7x24小时受理”规则，实际响应以管理员操作时间为准。
