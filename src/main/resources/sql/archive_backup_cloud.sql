-- 归档与云备份增量脚本：部署前由 DBA 在目标 xsg 数据库执行一次。
-- 不修改 schema.sql / DataInitializer.java；重复执行 ALTER 会提示列已存在，可先检查 information_schema。

ALTER TABLE backup_record
    ADD COLUMN cloud_key VARCHAR(500) DEFAULT NULL COMMENT '云对象键' AFTER status,
    ADD COLUMN cloud_status VARCHAR(16) NOT NULL DEFAULT 'LOCAL'
        COMMENT '云端状态: LOCAL未配置/SUCCESS成功/FAIL失败' AFTER cloud_key;

CREATE TABLE IF NOT EXISTS portal_page_version (
    id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    page_id            BIGINT       NOT NULL COMMENT '当前页面ID(portal_page.id)',
    version_no         INT          NOT NULL COMMENT '页面内递增版本号',
    blocks_json        LONGTEXT     DEFAULT NULL COMMENT '页面区块JSON快照',
    device_config_json LONGTEXT     DEFAULT NULL COMMENT '多终端配置JSON快照',
    page_status        VARCHAR(16)  DEFAULT NULL COMMENT '快照时页面状态',
    action             VARCHAR(32)  NOT NULL COMMENT '操作类型: INIT/SAVE/PUBLISH/OFFLINE/RESTORE',
    remark             VARCHAR(500) DEFAULT NULL COMMENT '操作说明',
    operator_id        BIGINT       DEFAULT NULL COMMENT '操作人ID',
    create_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '快照时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_page_version (page_id, version_no),
    KEY idx_page_version_time (page_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '可视化页面历史版本';

-- 已有页面无法还原此前历史，仅为尚无任何快照的现存页面补一条 INIT 当前状态。
INSERT INTO portal_page_version (
    page_id, version_no, blocks_json, device_config_json,
    page_status, action, remark, operator_id, create_time
)
SELECT p.id, 1, p.blocks_json, p.device_config_json,
       p.status, 'INIT', '迁移时初始页面快照', p.creator_id, COALESCE(p.update_time, p.create_time)
FROM portal_page p
WHERE p.deleted = 0
  AND NOT EXISTS (
      SELECT 1 FROM portal_page_version v WHERE v.page_id = p.id
  );
