-- =====================================================================
-- 宁化一中数字化校史馆平台 数据库脚本
-- 全部为 CREATE TABLE IF NOT EXISTS，可幂等重复执行
-- 字符集 utf8mb4，引擎 InnoDB
-- =====================================================================

-- ---------------------------------------------------------------------
-- 第一阶段：系统底座
-- ---------------------------------------------------------------------

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password        VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
    nickname        VARCHAR(64)  DEFAULT NULL COMMENT '昵称/姓名',
    avatar          VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    phone           VARCHAR(32)  DEFAULT NULL COMMENT '手机号',
    email           VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    last_login_time DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 1已删除 0正常',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    code        VARCHAR(64) NOT NULL COMMENT '角色编码(唯一)',
    name        VARCHAR(64) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除: 1已删除 0正常',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

-- 用户-角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户角色关联表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT       DEFAULT NULL COMMENT '操作用户ID',
    username     VARCHAR(64)  DEFAULT NULL COMMENT '操作用户名',
    module       VARCHAR(64)  DEFAULT NULL COMMENT '所属模块',
    description  VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
    method       VARCHAR(255) DEFAULT NULL COMMENT '方法签名',
    request_url  VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
    request_ip   VARCHAR(64)  DEFAULT NULL COMMENT '请求IP',
    params       VARCHAR(2000) DEFAULT NULL COMMENT '请求参数',
    cost_ms      BIGINT       DEFAULT NULL COMMENT '耗时(毫秒)',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1成功 0失败',
    error_msg    VARCHAR(2000) DEFAULT NULL COMMENT '异常信息',
    prev_hash    CHAR(64)     DEFAULT NULL COMMENT '上一条日志哈希',
    log_hash     CHAR(64)     DEFAULT NULL COMMENT '当前日志哈希',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_username (username),
    KEY idx_module (module),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

-- 文件表
CREATE TABLE IF NOT EXISTS sys_file (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    original_name VARCHAR(255) DEFAULT NULL COMMENT '原始文件名',
    file_name     VARCHAR(255) DEFAULT NULL COMMENT '存储文件名',
    file_path     VARCHAR(500) DEFAULT NULL COMMENT '磁盘存储路径',
    file_url      VARCHAR(500) DEFAULT NULL COMMENT '访问URL',
    file_size     BIGINT       DEFAULT NULL COMMENT '文件大小(字节)',
    content_type  VARCHAR(128) DEFAULT NULL COMMENT 'MIME类型',
    biz_type      VARCHAR(64)  DEFAULT NULL COMMENT '业务类型',
    uploader_id   BIGINT       DEFAULT NULL COMMENT '上传人ID',
    file_hash     CHAR(64)     DEFAULT NULL COMMENT '文件内容SHA-256摘要',
    cloud_key     VARCHAR(500) DEFAULT NULL COMMENT 'S3兼容云存储对象键',
    cloud_status  VARCHAR(16) NOT NULL DEFAULT 'LOCAL' COMMENT '云镜像状态: LOCAL/SUCCESS/FAIL',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文件表';

-- ---------------------------------------------------------------------
-- 第二阶段预建：项目管理
-- ---------------------------------------------------------------------

-- 项目表
CREATE TABLE IF NOT EXISTS pm_project (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(128)  NOT NULL COMMENT '项目名称',
    intro        TEXT          DEFAULT NULL COMMENT '项目简介',
    start_date   DATE          DEFAULT NULL COMMENT '开始日期',
    end_date     DATE          DEFAULT NULL COMMENT '结束日期',
    status       VARCHAR(32)   NOT NULL DEFAULT 'PLANNING' COMMENT '项目状态',
    budget_total DECIMAL(14,2) DEFAULT NULL COMMENT '预算总额（元）',
    budget_status VARCHAR(16)  NOT NULL DEFAULT 'EDITING' COMMENT '预算审批状态: EDITING编辑中/SUBMITTED待审批/APPROVED已通过',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '项目表';

-- 预算科目表
CREATE TABLE IF NOT EXISTS pm_budget_item (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id      BIGINT        NOT NULL COMMENT '项目ID',
    parent_id       BIGINT        DEFAULT NULL COMMENT '父科目ID',
    item_name       VARCHAR(128)  NOT NULL COMMENT '科目名称',
    amount          DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '预算金额（元）',
    used_amount     DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已使用金额（元）',
    reserved_amount DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '预留金额（元）',
    purpose         VARCHAR(500)  DEFAULT NULL COMMENT '用途说明',
    review_status   VARCHAR(16)   NOT NULL DEFAULT 'DRAFT' COMMENT '单项审核状态: DRAFT/PENDING/APPROVED/REJECTED',
    review_remark   VARCHAR(500)  DEFAULT NULL COMMENT '审核意见',
    submitter_id    BIGINT        DEFAULT NULL COMMENT '提交人ID',
    submit_time     DATETIME      DEFAULT NULL COMMENT '提交审核时间',
    reviewer_id     BIGINT        DEFAULT NULL COMMENT '审核人ID',
    review_time     DATETIME      DEFAULT NULL COMMENT '审核时间',
    sort            INT           NOT NULL DEFAULT 0 COMMENT '排序',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预算科目表';

-- 预算归档文件表
CREATE TABLE IF NOT EXISTS pm_budget_file (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id BIGINT      NOT NULL COMMENT '项目ID',
    item_id    BIGINT      DEFAULT NULL COMMENT '预算科目ID',
    file_id    BIGINT      NOT NULL COMMENT '文件ID(sys_file)',
    file_kind  VARCHAR(32) DEFAULT NULL COMMENT '文件类别(凭证/合同/发票等)',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_item (item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预算归档文件表';

-- 纲要/设计方向版本表
CREATE TABLE IF NOT EXISTS pm_outline_doc (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id BIGINT      NOT NULL COMMENT '项目ID',
    doc_type   VARCHAR(32) NOT NULL COMMENT '文档类型(纲要/设计方向)',
    title      VARCHAR(255) DEFAULT NULL COMMENT '标题',
    content    LONGTEXT    DEFAULT NULL COMMENT '内容',
    version_no INT         NOT NULL DEFAULT 1 COMMENT '版本号',
    status     VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
    remark     VARCHAR(500) DEFAULT NULL COMMENT '备注',
    creator_id BIGINT      DEFAULT NULL COMMENT '创建人ID',
    create_time DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '纲要/设计方向版本表';

-- 任务/Gantt 表
CREATE TABLE IF NOT EXISTS pm_task (
    id             BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id     BIGINT      NOT NULL COMMENT '项目ID',
    section_code   VARCHAR(64) DEFAULT NULL COMMENT '关联板块编码',
    task_name      VARCHAR(255) NOT NULL COMMENT '任务名称',
    assignee_id    BIGINT      DEFAULT NULL COMMENT '负责人ID',
    publisher_id   BIGINT      DEFAULT NULL COMMENT '发布人ID',
    checklist_json TEXT        DEFAULT NULL COMMENT '清单项JSON([{name,weight,done,date}])',
    execution_note TEXT        DEFAULT NULL COMMENT '执行人最新执行说明',
    evidence_json  TEXT        DEFAULT NULL COMMENT '执行凭证JSON([{fileId,name,url}])',
    started_at     DATETIME    DEFAULT NULL COMMENT '实际开始时间',
    completed_at   DATETIME    DEFAULT NULL COMMENT '实际完成时间',
    start_date     DATE        DEFAULT NULL COMMENT '开始日期',
    end_date       DATE        DEFAULT NULL COMMENT '结束日期',
    progress       INT         NOT NULL DEFAULT 0 COMMENT '进度(0-100)',
    status         VARCHAR(32) NOT NULL DEFAULT 'TODO' COMMENT '状态',
    accept_standard VARCHAR(500) DEFAULT NULL COMMENT '验收标准',
    parent_id      BIGINT      DEFAULT NULL COMMENT '父任务ID',
    sort           INT         NOT NULL DEFAULT 0 COMMENT '排序',
    create_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted        TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务/Gantt表';

-- 工作日志表
CREATE TABLE IF NOT EXISTS pm_work_log (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    task_id     BIGINT      NOT NULL COMMENT '任务ID',
    user_id     BIGINT      NOT NULL COMMENT '填写人ID',
    content     TEXT        DEFAULT NULL COMMENT '工作内容',
    problem     TEXT        DEFAULT NULL COMMENT '遇到的问题',
    result      TEXT        DEFAULT NULL COMMENT '结果/产出',
    log_date    DATE        DEFAULT NULL COMMENT '日志日期',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_task (task_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工作日志表';

-- ---------------------------------------------------------------------
-- 第二阶段预建：征集管理
-- ---------------------------------------------------------------------

-- 征集活动表
CREATE TABLE IF NOT EXISTS col_campaign (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    title         VARCHAR(255) NOT NULL COMMENT '活动标题',
    content       TEXT        DEFAULT NULL COMMENT '活动说明',
    cover_file_id BIGINT      DEFAULT NULL COMMENT '封面文件ID',
    start_time    DATETIME    DEFAULT NULL COMMENT '开始时间',
    end_time      DATETIME    DEFAULT NULL COMMENT '结束时间',
    status        VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
    view_count    INT         NOT NULL DEFAULT 0 COMMENT '浏览次数',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '征集活动表';

-- 投稿表
CREATE TABLE IF NOT EXISTS col_submission (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    campaign_id     BIGINT      NOT NULL COMMENT '征集活动ID',
    contributor_name VARCHAR(64) DEFAULT NULL COMMENT '投稿人姓名',
    contact         VARCHAR(128) DEFAULT NULL COMMENT '联系方式',
    is_anonymous    TINYINT     NOT NULL DEFAULT 0 COMMENT '是否匿名: 1是 0否',
    material_type   VARCHAR(32) DEFAULT NULL COMMENT '资料类型',
    title           VARCHAR(255) DEFAULT NULL COMMENT '资料标题',
    description     TEXT        DEFAULT NULL COMMENT '资料描述',
    era             VARCHAR(64) DEFAULT NULL COMMENT '所属年代',
    status          VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING待审/APPROVED通过/REJECTED驳回',
    audit_remark    VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    donor_info      VARCHAR(500) DEFAULT NULL COMMENT '捐赠人信息',
    sensitive_flag  TINYINT     NOT NULL DEFAULT 0 COMMENT '是否命中敏感内容: 1是 0否',
    hit_words       VARCHAR(500) DEFAULT NULL COMMENT '内部可见的敏感命中词',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_campaign (campaign_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '投稿表';

-- 投稿附件表
CREATE TABLE IF NOT EXISTS col_submission_file (
    id            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    submission_id BIGINT NOT NULL COMMENT '投稿ID',
    file_id       BIGINT NOT NULL COMMENT '文件ID(sys_file)',
    PRIMARY KEY (id),
    KEY idx_submission (submission_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '投稿附件表';

-- ---------------------------------------------------------------------
-- 第二阶段预建：板块内容管理
-- ---------------------------------------------------------------------

-- 板块表
CREATE TABLE IF NOT EXISTS sec_section (
    id     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    code   VARCHAR(64) NOT NULL COMMENT '板块编码(唯一)',
    name   VARCHAR(64) NOT NULL COMMENT '板块名称',
    icon   VARCHAR(16) DEFAULT NULL COMMENT '板块图标(emoji)',
    intro  VARCHAR(255) DEFAULT NULL COMMENT '展馆导览板块简介',
    sort   INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '板块表';

-- 板块内容表
CREATE TABLE IF NOT EXISTS sec_content (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    section_id    BIGINT      NOT NULL COMMENT '板块ID',
    title         VARCHAR(255) NOT NULL COMMENT '标题',
    content       LONGTEXT    DEFAULT NULL COMMENT '正文',
    content_type  VARCHAR(32) DEFAULT NULL COMMENT '内容类型',
    cover_file_id BIGINT      DEFAULT NULL COMMENT '封面文件ID',
    is_top        TINYINT     NOT NULL DEFAULT 0 COMMENT '是否置顶: 1是 0否',
    publish_time  DATETIME    DEFAULT NULL COMMENT '发布时间',
    status        VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT草稿/PENDING待审/PUBLISHED已发布/OFFLINE下架',
    creator_id    BIGINT      DEFAULT NULL COMMENT '创建人ID',
    auditor_id    BIGINT      DEFAULT NULL COMMENT '审核人ID',
    audit_remark  VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    sensitive_flag TINYINT     NOT NULL DEFAULT 0 COMMENT '是否命中敏感内容: 1是 0否',
    hit_words     VARCHAR(500) DEFAULT NULL COMMENT '内部可见的敏感命中词',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_section (section_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '板块内容表';

-- 板块内容版本表
CREATE TABLE IF NOT EXISTS sec_content_version (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    content_id  BIGINT      NOT NULL COMMENT '内容ID',
    version_no  INT         NOT NULL COMMENT '版本号',
    title       VARCHAR(255) DEFAULT NULL COMMENT '标题',
    content     LONGTEXT    DEFAULT NULL COMMENT '内容',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '版本备注',
    operator_id BIGINT      DEFAULT NULL COMMENT '操作人ID',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_content (content_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '板块内容版本表';

-- ---------------------------------------------------------------------
-- 第二阶段预建：资料库与AI素材
-- ---------------------------------------------------------------------

-- 资料库表
CREATE TABLE IF NOT EXISTS lib_material (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    category    VARCHAR(32) NOT NULL COMMENT '分类(图片/视频/文档/荣誉/人物/活动/大事记/案例/校庆)',
    title       VARCHAR(255) NOT NULL COMMENT '标题',
    description TEXT        DEFAULT NULL COMMENT '描述',
    file_id     BIGINT      DEFAULT NULL COMMENT '文件ID(sys_file)',
    tags        VARCHAR(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
    year        VARCHAR(16) DEFAULT NULL COMMENT '所属年份/年代',
    edition     VARCHAR(32) DEFAULT NULL COMMENT '校庆届别(仅校庆分类使用, 如"90周年")',
    anniversary_type VARCHAR(32) DEFAULT NULL COMMENT '校庆资料类型: VIDEO影像/DOC文稿/GUEST嘉宾/ACTIVITY活动/RETURN校友返校',
    source      VARCHAR(255) DEFAULT NULL COMMENT '来源',
    source_type VARCHAR(32) DEFAULT NULL COMMENT '来源类型(AI采集/人工上传/征集)',
    status      VARCHAR(32) NOT NULL DEFAULT 'ENABLED' COMMENT '状态',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_category (category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '资料库表';

-- AI探查词库表
CREATE TABLE IF NOT EXISTS ai_keyword (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    section_code VARCHAR(64) NOT NULL COMMENT '板块编码',
    keyword      VARCHAR(128) NOT NULL COMMENT '探查关键词',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    PRIMARY KEY (id),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI探查词库表';

-- AI素材池表
CREATE TABLE IF NOT EXISTS ai_material (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    section_code VARCHAR(64) NOT NULL COMMENT '板块编码',
    title        VARCHAR(255) DEFAULT NULL COMMENT '标题',
    summary      VARCHAR(1000) DEFAULT NULL COMMENT '摘要',
    source_url   VARCHAR(500) DEFAULT NULL COMMENT '来源URL',
    file_id      BIGINT      DEFAULT NULL COMMENT '本地原始图片或扫描件ID',
    source_name  VARCHAR(128) DEFAULT NULL COMMENT '来源名称',
    content      LONGTEXT    DEFAULT NULL COMMENT '正文',
    ai_tags      VARCHAR(500) DEFAULT NULL COMMENT 'AI标签',
    status       VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING待审/ADOPTED已采用/DISCARDED已废弃',
    content_id   BIGINT      DEFAULT NULL COMMENT '已生成的板块内容ID',
    audit_remark VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    assignee_id  BIGINT      DEFAULT NULL COMMENT '自动分派的板块负责人ID',
    assigned_at  DATETIME    DEFAULT NULL COMMENT '分派时间',
    collected_at DATETIME    DEFAULT NULL COMMENT '采集时间',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI素材池表';

-- 访问统计表
CREATE TABLE IF NOT EXISTS visit_log (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    page         VARCHAR(128) DEFAULT NULL COMMENT '访问页面',
    section_code VARCHAR(64)  DEFAULT NULL COMMENT '板块编码',
    ip           VARCHAR(64)  DEFAULT NULL COMMENT '访问IP',
    user_agent   VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    visit_date   DATE         DEFAULT NULL COMMENT '访问日期',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_visit_date (visit_date),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '访问统计表';

-- AI探查来源(RSS)表
CREATE TABLE IF NOT EXISTS ai_source (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    section_code VARCHAR(64) DEFAULT NULL COMMENT '板块编码',
    source_name  VARCHAR(128) DEFAULT NULL COMMENT '来源名称',
    source_url   VARCHAR(500) DEFAULT NULL COMMENT '来源URL(RSS/Atom)',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI探查来源(RSS)';

-- 门户设置表
CREATE TABLE IF NOT EXISTS portal_setting (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    setting_key   VARCHAR(64)  NOT NULL COMMENT '设置键',
    setting_value VARCHAR(2000) DEFAULT NULL COMMENT '设置值',
    remark        VARCHAR(255) DEFAULT NULL COMMENT '备注',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_setting_key (setting_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '门户设置';

-- 备份记录表
CREATE TABLE IF NOT EXISTS backup_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    file_name   VARCHAR(255) DEFAULT NULL COMMENT '备份文件名',
    file_path   VARCHAR(500) DEFAULT NULL COMMENT '备份文件路径',
    file_size   BIGINT       DEFAULT NULL COMMENT '文件大小(字节)',
    backup_type VARCHAR(16)  DEFAULT NULL COMMENT '备份类型: DAILY日/MONTHLY月/MANUAL手动',
    status      VARCHAR(16)  DEFAULT NULL COMMENT '状态: SUCCESS/FAIL',
    cloud_key   VARCHAR(500) DEFAULT NULL COMMENT 'S3兼容云存储对象键',
    cloud_status VARCHAR(16) NOT NULL DEFAULT 'LOCAL' COMMENT '云端状态: LOCAL未配置/SUCCESS成功/FAIL失败',
    message     VARCHAR(500) DEFAULT NULL COMMENT '备注/错误信息',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '备份记录';

-- AI采集运行日志表
CREATE TABLE IF NOT EXISTS ai_collect_log (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    trigger_type VARCHAR(16) DEFAULT NULL COMMENT '触发方式: MANUAL手动/SCHEDULED定时',
    section_code VARCHAR(64) DEFAULT NULL COMMENT '板块编码',
    fetched      INT         DEFAULT 0 COMMENT '抓取条数',
    inserted     INT         DEFAULT 0 COMMENT '新入库条数',
    duplicated   INT         DEFAULT 0 COMMENT '重复跳过条数',
    filtered     INT         DEFAULT 0 COMMENT '敏感词过滤条数',
    duration_ms  BIGINT      DEFAULT NULL COMMENT '耗时(毫秒)',
    message      VARCHAR(500) DEFAULT NULL COMMENT '执行摘要信息',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_section (section_code),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI采集运行日志';

-- 用户授权板块表(EDITOR 板块级权限隔离)
CREATE TABLE IF NOT EXISTS sys_user_section (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT      NOT NULL COMMENT '用户ID',
    section_code VARCHAR(64) NOT NULL COMMENT '授权板块编码',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_section (user_id, section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户授权板块表';

-- 项目团队成员表(岗位架构)
CREATE TABLE IF NOT EXISTS pm_project_member (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id   BIGINT      NOT NULL COMMENT '项目ID',
    user_id      BIGINT      NOT NULL COMMENT '成员用户ID',
    duty         VARCHAR(32) NOT NULL COMMENT '岗位: DIRECTOR总负责人/TECH技术负责人/PLAN策划负责人/DATA资料负责人/SECTION板块专项负责人',
    permission   VARCHAR(128) DEFAULT NULL COMMENT '项目权限: BUDGET预算/OUTLINE纲要/TASK任务/REVIEW审核,逗号分隔',
    section_code VARCHAR(64) DEFAULT NULL COMMENT '板块专项负责人时填写',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '项目团队成员表';

-- 收资清单表(分板块收资项与缺项跟踪)
CREATE TABLE IF NOT EXISTS pm_collect_item (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id   BIGINT       NOT NULL COMMENT '项目ID',
    section_code VARCHAR(64)  DEFAULT NULL COMMENT '板块编码',
    item_name    VARCHAR(128) NOT NULL COMMENT '收资项名称',
    required     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否必收: 1必收 0选收',
    status       VARCHAR(16)  NOT NULL DEFAULT 'MISSING' COMMENT '状态: MISSING缺失/COLLECTED已收',
    material_id  BIGINT       DEFAULT NULL COMMENT '关联资料库资料ID',
    remark       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收资清单表';

-- 纲要评审意见表
CREATE TABLE IF NOT EXISTS pm_outline_review (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    outline_id  BIGINT      NOT NULL COMMENT '纲要文档ID',
    reviewer_id BIGINT      NOT NULL COMMENT '评审人ID',
    opinion     TEXT        DEFAULT NULL COMMENT '评审意见',
    result      VARCHAR(16) DEFAULT NULL COMMENT '结论: APPROVE同意/REJECT退回/COMMENT建议',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_outline (outline_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '纲要评审意见表';

-- 纲要附件表(方案文件/效果图/说明文档)
CREATE TABLE IF NOT EXISTS pm_outline_file (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    outline_id  BIGINT      NOT NULL COMMENT '纲要文档ID',
    file_id     BIGINT      NOT NULL COMMENT '文件ID(sys_file)',
    file_kind   VARCHAR(16) DEFAULT NULL COMMENT '附件类别: PLAN方案文件/EFFECT效果图/DESC说明文档',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_outline (outline_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '纲要附件表';

-- 意向需求存档表
CREATE TABLE IF NOT EXISTS pm_requirement (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id  BIGINT       NOT NULL COMMENT '项目ID',
    dept        VARCHAR(64)  DEFAULT NULL COMMENT '提出部门',
    title       VARCHAR(255) DEFAULT NULL COMMENT '需求标题',
    content     TEXT         DEFAULT NULL COMMENT '需求内容',
    highlight   VARCHAR(500) DEFAULT NULL COMMENT '特色亮点',
    status      VARCHAR(16)  NOT NULL DEFAULT 'NEW' COMMENT '状态: NEW待评估/ADOPTED已采纳/ARCHIVED已归档',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '意向需求存档表';

-- 成果归档包表（按项目打包归档，锁定不可修改）
CREATE TABLE IF NOT EXISTS pm_result_package (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    project_id  BIGINT       NOT NULL COMMENT '项目ID',
    title       VARCHAR(255) NOT NULL COMMENT '成果包标题',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '归档说明',
    file_path   VARCHAR(500) NOT NULL COMMENT 'ZIP 文件路径',
    file_size   BIGINT       DEFAULT 0 COMMENT '文件大小(字节)',
    status      VARCHAR(16)  NOT NULL DEFAULT 'LOCKED' COMMENT '状态(LOCKED已归档锁定)',
    creator_id  BIGINT       DEFAULT NULL COMMENT '归档人ID',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '归档时间',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成果归档包表';

-- 可视化编辑页面表（拖拽编辑器：图文/视频/时间轴/荣誉墙/校友名录区块）
CREATE TABLE IF NOT EXISTS portal_page (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(128) NOT NULL COMMENT '页面名称',
    section_code VARCHAR(64)  DEFAULT NULL COMMENT '所属板块',
    blocks_json  LONGTEXT     DEFAULT NULL COMMENT '页面区块JSON(图文/视频/时间轴/荣誉墙/校友名录)',
    device_config_json LONGTEXT DEFAULT NULL COMMENT '多终端配置JSON(PC/手机/平板/LED/触控屏)',
    status       VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态(DRAFT草稿/PUBLISHED已发布/OFFLINE已下架)',
    publish_time DATETIME     DEFAULT NULL COMMENT '发布时间',
    creator_id   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_section (section_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '可视化编辑页面表';

-- 方案设计过程事件表：版本、审核、评审、附件操作全程留痕
CREATE TABLE IF NOT EXISTS pm_outline_event (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    outline_id  BIGINT       NOT NULL COMMENT '纲要版本ID',
    project_id  BIGINT       NOT NULL COMMENT '项目ID',
    event_type  VARCHAR(32)  NOT NULL COMMENT '事件类型',
    title       VARCHAR(255) NOT NULL COMMENT '事件标题',
    description TEXT         DEFAULT NULL COMMENT '事件详情',
    operator_id BIGINT       DEFAULT NULL COMMENT '操作人ID',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_outline_time (outline_id, create_time),
    KEY idx_project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '方案设计过程事件表';

-- 运维工单：登记、SLA 响应、处理、甲方确认与归档闭环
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

-- 可视化页面版本：编辑、发布、下架和恢复均保留不可变快照
CREATE TABLE IF NOT EXISTS portal_page_version (
    id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    page_id            BIGINT       NOT NULL COMMENT '可视化页面ID',
    version_no         INT          NOT NULL COMMENT '版本号',
    blocks_json        LONGTEXT     DEFAULT NULL COMMENT '页面区块快照JSON',
    device_config_json LONGTEXT     DEFAULT NULL COMMENT '多终端配置快照JSON',
    page_status        VARCHAR(16)  DEFAULT NULL COMMENT '版本对应页面状态',
    action             VARCHAR(32)  DEFAULT NULL COMMENT 'CREATE/UPDATE/PUBLISH/OFFLINE/RESTORE',
    remark             VARCHAR(500) DEFAULT NULL COMMENT '版本说明',
    operator_id        BIGINT       DEFAULT NULL COMMENT '操作人ID',
    create_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '版本时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_page_version (page_id, version_no),
    KEY idx_page_version_time (page_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '可视化页面版本表';
