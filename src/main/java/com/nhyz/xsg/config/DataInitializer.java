package com.nhyz.xsg.config;

import com.nhyz.xsg.entity.po.AiKeyword;
import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.entity.po.SysUserSection;
import com.nhyz.xsg.mapper.AiKeywordMapper;
import com.nhyz.xsg.mapper.AiSourceMapper;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PortalSettingMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.mapper.SysUserRoleMapper;
import com.nhyz.xsg.mapper.SysUserSectionMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 内置数据初始化: 首次启动插入内置角色、admin 账号、七大板块、默认项目与门户设置。 所有初始化均为幂等: 对应表已有数据则跳过, 保证重复启动不会产生重复种子数据 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysRoleMapper roleMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysUserSectionMapper userSectionMapper;
    private final PasswordEncoder passwordEncoder;
    private final SecSectionMapper sectionMapper;
    private final PmProjectMapper projectMapper;
    private final PortalSettingMapper portalSettingMapper;
    private final AiKeywordMapper aiKeywordMapper;
    private final AiSourceMapper aiSourceMapper;
    private final PmCollectItemMapper collectItemMapper;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    /** 应用启动后执行, 整体放在一个事务中, 任一环节失败则回滚避免半成品数据 */
    @Override
    @Transactional
    public void run(String... args) {
        initRoles();
        initAdmin();
        initSections();
        initInitialUsers();
        initDefaultProject();
        initPortalSettings();
        initPortalLayoutSetting();
        initLibMaterialEditionColumn();
        initOutlineEventTable();
        initAiKeywords();
        initAiSources();
        initCollectItems();
    }

    /** 校史馆项目初始负责人固定为 admin，同时赋予全部项目权限；重复启动保持幂等。 */
    private void ensureAdminDirector() {
        SysUser admin = userMapper.selectByUsername("admin");
        if (admin == null || projectMapper.selectById(1L) == null) {
            return;
        }
        List<PmProjectMember> records =
                jdbcTemplate.query(
                        "SELECT id, user_id, duty, permission FROM pm_project_member WHERE project_id = 1 AND user_id = ?",
                        (rs, rowNum) -> {
                            PmProjectMember m = new PmProjectMember();
                            m.setId(rs.getLong("id"));
                            m.setUserId(rs.getLong("user_id"));
                            m.setDuty(rs.getString("duty"));
                            m.setPermission(rs.getString("permission"));
                            return m;
                        },
                        admin.getId());
        String allPermissions = "BUDGET,OUTLINE,TASK,REVIEW";
        if (records.isEmpty()) {
            jdbcTemplate.update(
                    "INSERT INTO pm_project_member(project_id,user_id,duty,permission,remark) VALUES(1,?,'DIRECTOR',?,'系统初始项目负责人')",
                    admin.getId(),
                    allPermissions);
            log.info("已为校史馆项目初始化项目负责人: admin");
        } else {
            // 即使旧库把 admin 建成普通成员，也升级为初始负责人并补齐权限。
            jdbcTemplate.update(
                    "UPDATE pm_project_member SET duty='DIRECTOR', permission=? WHERE id=?",
                    allPermissions,
                    records.get(0).getId());
        }
    }

    /** 兼容老库: lib_material 增加校庆届别 edition 列(不存在才 ALTER) */
    private void initLibMaterialEditionColumn() {
        Integer count =
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'lib_material' AND COLUMN_NAME = 'edition'",
                        Integer.class);
        if (count != null && count == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE lib_material ADD COLUMN edition VARCHAR(32) DEFAULT NULL COMMENT '校庆届别(仅校庆分类使用)' AFTER year");
            log.info("lib_material 已补充 edition 列");
        }
        // 案例库字段: 版式/结构/亮点
        addColumnIfMissing(
                "lib_material", "layout_style", "VARCHAR(64) DEFAULT NULL COMMENT '案例版式'");
        addColumnIfMissing(
                "lib_material", "structure_desc", "VARCHAR(500) DEFAULT NULL COMMENT '案例结构'");
        addColumnIfMissing(
                "lib_material", "highlights", "VARCHAR(500) DEFAULT NULL COMMENT '案例亮点'");
        // AI 素材结构化线索字段: 人物/事件/年份(NER 提取)
        addColumnIfMissing(
                "ai_material", "persons", "VARCHAR(500) DEFAULT NULL COMMENT '人物线索(逗号分隔)'");
        addColumnIfMissing(
                "ai_material", "events", "VARCHAR(500) DEFAULT NULL COMMENT '事件线索(逗号分隔)'");
        addColumnIfMissing(
                "ai_material", "years", "VARCHAR(128) DEFAULT NULL COMMENT '年份线索(逗号分隔)'");
        // 板块图标字段(动态板块用)
        addColumnIfMissing("sec_section", "icon", "VARCHAR(16) DEFAULT NULL COMMENT '板块图标(emoji)'");
        addColumnIfMissing("sec_section", "intro", "VARCHAR(255) DEFAULT NULL COMMENT '展馆导览板块简介'");
        // 旧库只补空值，不覆盖用户已经修改过的图标或简介。
        Map<String, String[]> presentation = new LinkedHashMap<>();
        presentation.put("HISTORY", new String[] {"⛩", "百年学府的岁月足迹，从创校到今天的办学历程"});
        presentation.put("TEACHER", new String[] {"✒", "一代代教书育人者，立德树人的师者群像"});
        presentation.put("MORAL", new String[] {"✦", "党建引领，德育为先，培根铸魂的育人实践"});
        presentation.put("ACHIEVEMENT", new String[] {"❖", "桃李芬芳，硕果累累，学校发展的辉煌成就"});
        presentation.put("CULTURE", new String[] {"❀", "丰富多彩的校园生活，浸润心灵的文化氛围"});
        presentation.put("ALUMNI", new String[] {"✧", "遍布四海的校友英才，母校永远的骄傲"});
        presentation.put("FUTURE", new String[] {"☀", "面向未来的宏伟蓝图，续写新的百年华章"});
        presentation.forEach(
                (code, values) ->
                        jdbcTemplate.update(
                                "UPDATE sec_section SET icon=IF(NULLIF(icon,'') IS NULL,?,icon), intro=IF(NULLIF(intro,'') IS NULL,?,intro) WHERE code=?",
                                values[0],
                                values[1],
                                code));
        addColumnIfMissing(
                "portal_page", "device_config_json", "LONGTEXT DEFAULT NULL COMMENT '多终端配置JSON'");
        // 任务发布人与清单项字段
        addColumnIfMissing("pm_task", "publisher_id", "BIGINT DEFAULT NULL COMMENT '发布人ID'");
        addColumnIfMissing(
                "pm_task",
                "checklist_json",
                "TEXT DEFAULT NULL COMMENT '清单项JSON([{name,weight,done,date}])'");
        addColumnIfMissing("pm_task", "execution_note", "TEXT DEFAULT NULL COMMENT '执行人最新执行说明'");
        addColumnIfMissing("pm_task", "evidence_json", "TEXT DEFAULT NULL COMMENT '执行凭证JSON'");
        addColumnIfMissing("pm_task", "started_at", "DATETIME DEFAULT NULL COMMENT '实际开始时间'");
        addColumnIfMissing("pm_task", "completed_at", "DATETIME DEFAULT NULL COMMENT '实际完成时间'");
        // 预算按单个科目提交和审核，不使用整项目一次性审核。
        addColumnIfMissing(
                "pm_budget_item",
                "review_status",
                "VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '单项审核状态'");
        addColumnIfMissing(
                "pm_budget_item", "review_remark", "VARCHAR(500) DEFAULT NULL COMMENT '审核意见'");
        addColumnIfMissing("pm_budget_item", "submitter_id", "BIGINT DEFAULT NULL COMMENT '提交人ID'");
        addColumnIfMissing(
                "pm_budget_item", "submit_time", "DATETIME DEFAULT NULL COMMENT '提交审核时间'");
        addColumnIfMissing("pm_budget_item", "reviewer_id", "BIGINT DEFAULT NULL COMMENT '审核人ID'");
        addColumnIfMissing("pm_budget_item", "review_time", "DATETIME DEFAULT NULL COMMENT '审核时间'");
        // 项目成员岗位与权限分离：duty 存岗位，permission 存权限
        addColumnIfMissing(
                "pm_project_member",
                "permission",
                "VARCHAR(32) DEFAULT NULL COMMENT '权限(BUDGET预算/OUTLINE纲要/TASK任务/REVIEW审核)'");
        // 校史馆项目：超级管理员默认成为初始项目负责人
        ensureAdminDirector();
        // 预算审批状态
        addColumnIfMissing(
                "pm_project",
                "budget_status",
                "VARCHAR(16) NOT NULL DEFAULT 'EDITING' COMMENT '预算审批状态'");
        // 合同功能补齐：结构化校庆资料、收资关联、AI 分派、文件摘要与云镜像。
        addColumnIfMissing(
                "lib_material",
                "anniversary_type",
                "VARCHAR(32) DEFAULT NULL COMMENT '校庆资料类型: VIDEO/DOC/GUEST/ACTIVITY/RETURN'");
        addColumnIfMissing(
                "pm_collect_item", "material_id", "BIGINT DEFAULT NULL COMMENT '关联资料库资料ID'");
        addColumnIfMissing(
                "ai_material", "assignee_id", "BIGINT DEFAULT NULL COMMENT '自动分派的板块负责人ID'");
        addColumnIfMissing("ai_material", "assigned_at", "DATETIME DEFAULT NULL COMMENT '分派时间'");
        addColumnIfMissing("ai_material", "file_id", "BIGINT DEFAULT NULL COMMENT '本地原始图片或扫描件ID'");
        addColumnIfMissing("ai_material", "content_id", "BIGINT DEFAULT NULL COMMENT '已生成的板块内容ID'");
        addColumnIfMissing(
                "sys_file", "file_hash", "CHAR(64) DEFAULT NULL COMMENT '文件内容SHA-256摘要'");
        addColumnIfMissing(
                "sys_file", "cloud_key", "VARCHAR(500) DEFAULT NULL COMMENT 'S3兼容云存储对象键'");
        addColumnIfMissing(
                "sys_file",
                "cloud_status",
                "VARCHAR(16) NOT NULL DEFAULT 'LOCAL' COMMENT '云镜像状态: LOCAL/SUCCESS/FAIL'");
        addColumnIfMissing(
                "backup_record", "cloud_key", "VARCHAR(500) DEFAULT NULL COMMENT '云端备份对象键'");
        addColumnIfMissing(
                "backup_record",
                "cloud_status",
                "VARCHAR(16) NOT NULL DEFAULT 'LOCAL' COMMENT '云端状态: LOCAL/SUCCESS/FAIL'");
        // 敏感内容只作风险标记，最终发布仍必须经过人工审核。
        addColumnIfMissing(
                "sec_content",
                "sensitive_flag",
                "TINYINT NOT NULL DEFAULT 0 COMMENT '是否命中敏感内容: 1是 0否'");
        addColumnIfMissing(
                "sec_content", "hit_words", "VARCHAR(500) DEFAULT NULL COMMENT '内部可见的敏感命中词'");
        addColumnIfMissing(
                "col_submission",
                "sensitive_flag",
                "TINYINT NOT NULL DEFAULT 0 COMMENT '是否命中敏感内容: 1是 0否'");
        addColumnIfMissing(
                "col_submission", "hit_words", "VARCHAR(500) DEFAULT NULL COMMENT '内部可见的敏感命中词'");
        // 操作日志哈希链用于发现删除或篡改，历史空哈希在校验时单独标识。
        addColumnIfMissing(
                "sys_operation_log", "prev_hash", "CHAR(64) DEFAULT NULL COMMENT '上一条日志哈希'");
        addColumnIfMissing(
                "sys_operation_log", "log_hash", "CHAR(64) DEFAULT NULL COMMENT '当前日志哈希'");
    }

    /** 通用补列: 列不存在才 ALTER TABLE ADD COLUMN */
    private void addColumnIfMissing(String table, String column, String ddl) {
        Integer count =
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                        Integer.class,
                        table,
                        column);
        if (count != null && count == 0) {
            jdbcTemplate.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + ddl);
            log.info("{} 已补充 {} 列", table, column);
        }
    }

    /** 逐个补齐明确身份，并把旧的笼统审核员/编辑员迁移到细分角色。 */
    private void initRoles() {
        List<SysRole> roles =
                List.of(
                        buildRole("ADMIN", "超级管理员", "拥有系统全部权限"),
                        buildRole("VIEWER", "普通用户", "可浏览系统并参与被分配的项目"),
                        buildRole("SECTION_EDITOR", "单板块编辑员", "仅可编辑负责的对应板块"),
                        buildRole("FULL_EDITOR", "全板块编辑员", "可编辑全板块及资料库，可选派单板块/资料库编辑员"),
                        buildRole("LIB_EDITOR", "资料库编辑员", "仅可编辑资料库"),
                        buildRole("EXTERNAL_AUDITOR", "外部审核管理员", "负责征集活动与线上投稿审核"),
                        buildRole("INTERNAL_AUDITOR", "内部审核管理员", "负责板块内容审核，可选派外部审核员"));
        for (SysRole role : roles) {
            Long count = roleMapper.countByCode(role.getCode());
            if (count == null || count == 0) {
                roleMapper.insert(role);
            }
        }
        migrateLegacyRole("EDITOR", List.of("SECTION_EDITOR"));
        migrateLegacyRole("AUDITOR", List.of("INTERNAL_AUDITOR", "EXTERNAL_AUDITOR"));
    }

    /** 迁移旧角色关系到新身份，成功后删除旧角色，避免角色管理里继续出现歧义项。 */
    private void migrateLegacyRole(String legacyCode, List<String> targetCodes) {
        SysRole legacy = roleMapper.selectByCode(legacyCode);
        if (legacy == null) {
            return;
        }
        List<SysUserRole> relations = userRoleMapper.selectByRoleId(legacy.getId());
        for (SysUserRole relation : relations) {
            for (String target : targetCodes) {
                ensureUserRole(relation.getUserId(), target);
            }
        }
        userRoleMapper.deleteByRoleId(legacy.getId());
        roleMapper.deleteById(legacy.getId());
    }

    /** 各明确身份提供一个初始账号；已有账号只补角色，不重置其密码。 */
    private void initInitialUsers() {
        String[][] accounts = {
            {"editor_history", "历史板块编辑员", "SECTION_EDITOR", "HISTORY"},
            {"editor_full", "全板块编辑员", "FULL_EDITOR", ""},
            {"library_editor", "资料库编辑员", "LIB_EDITOR", ""},
            {"auditor_internal", "内部审核管理员", "INTERNAL_AUDITOR", ""},
            {"auditor_external", "外部审核管理员", "EXTERNAL_AUDITOR", ""},
            {"viewer", "普通用户", "VIEWER", ""}
        };
        for (String[] account : accounts) {
            SysUser user = userMapper.selectByUsername(account[0]);
            if (user == null) {
                user = new SysUser();
                user.setUsername(account[0]);
                user.setPassword(passwordEncoder.encode("12345678"));
                user.setNickname(account[1]);
                user.setStatus(1);
                userMapper.insert(user);
            }
            ensureUserRole(user.getId(), account[2]);
            if (StringUtils.hasText(account[3])) {
                ensureUserSection(user.getId(), account[3]);
            }
        }
    }

    private void ensureUserRole(Long userId, String roleCode) {
        SysRole role = roleMapper.selectByCode(roleCode);
        if (role == null) {
            return;
        }
        Long count = userRoleMapper.countByUserIdAndRoleId(userId, role.getId());
        if (count == null || count == 0) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(userId);
            relation.setRoleId(role.getId());
            userRoleMapper.insert(relation);
        }
    }

    private void ensureUserSection(Long userId, String sectionCode) {
        Long count = userSectionMapper.countByUserIdAndSectionCode(userId, sectionCode);
        if (count == null || count == 0) {
            SysUserSection relation = new SysUserSection();
            relation.setUserId(userId);
            relation.setSectionCode(sectionCode);
            userSectionMapper.insert(relation);
        }
    }

    private SysRole buildRole(String code, String name, String description) {
        SysRole role = new SysRole();
        role.setCode(code);
        role.setName(name);
        role.setDescription(description);
        role.setStatus(1);
        return role;
    }

    /** 初始化管理员账号: 用户表为空才插入(幂等), 账号 admin/admin123, 并绑定 ADMIN 角色 */
    private void initAdmin() {
        Long count = userMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNickname("系统管理员");
        admin.setStatus(1);
        userMapper.insert(admin);

        // 关联 ADMIN 角色(角色由 initRoles 先行插入, 正常必存在, 此处仍判空兜底)
        SysRole adminRole = roleMapper.selectByCode("ADMIN");
        if (adminRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(admin.getId());
            userRole.setRoleId(adminRole.getId());
            userRoleMapper.insert(userRole);
        }
        log.info("初始化管理员账号完成");
    }

    /** 初始化内容板块: 板块表为空才插入(幂等), 共七大板块, 按 sort 控制展示顺序 */
    private void initSections() {
        Long count = sectionMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        List<SecSection> sections =
                List.of(
                        buildSection("HISTORY", "历史沿革", 1),
                        buildSection("TEACHER", "师资队伍", 2),
                        buildSection("MORAL", "德育党建", 3),
                        buildSection("ACHIEVEMENT", "办学成果", 4),
                        buildSection("CULTURE", "校园文化", 5),
                        buildSection("ALUMNI", "校友风采", 6),
                        buildSection("FUTURE", "未来规划", 7));
        sections.forEach(sectionMapper::insert);
        log.info("初始化板块完成: 共{}个", sections.size());
    }

    private SecSection buildSection(String code, String name, int sort) {
        Map<String, String> intros =
                Map.of(
                        "HISTORY", "百年学府的岁月足迹，从创校到今天的办学历程",
                        "TEACHER", "一代代教书育人者，立德树人的师者群像",
                        "MORAL", "党建引领，德育为先，培根铸魂的育人实践",
                        "ACHIEVEMENT", "桃李芬芳，硕果累累，学校发展的辉煌成就",
                        "CULTURE", "丰富多彩的校园生活，浸润心灵的文化氛围",
                        "ALUMNI", "遍布四海的校友英才，母校永远的骄傲",
                        "FUTURE", "面向未来的宏伟蓝图，续写新的百年华章");
        Map<String, String> icons =
                Map.of(
                        "HISTORY",
                        "⛩",
                        "TEACHER",
                        "✒",
                        "MORAL",
                        "✦",
                        "ACHIEVEMENT",
                        "❖",
                        "CULTURE",
                        "❀",
                        "ALUMNI",
                        "✧",
                        "FUTURE",
                        "☀");
        SecSection section = new SecSection();
        section.setCode(code);
        section.setName(name);
        section.setIcon(icons.get(code));
        section.setIntro(intros.get(code));
        section.setSort(sort);
        section.setStatus(1);
        return section;
    }

    /** 初始化默认项目: 项目表为空才插入(幂等), 生成一个当年 3/1~12/31 进行中的总项目 */
    private void initDefaultProject() {
        Long count = projectMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        int year = LocalDate.now().getYear();
        PmProject project = new PmProject();
        project.setName("宁化一中数字化校史馆建设项目");
        project.setIntro("宁化一中数字化校史馆平台建设项目");
        project.setStartDate(LocalDate.of(year, 3, 1));
        project.setEndDate(LocalDate.of(year, 12, 31));
        project.setStatus(PmProject.STATUS_IN_PROGRESS);
        projectMapper.insert(project);
        log.info("初始化默认项目完成: {}", project.getName());
    }

    /** 初始化门户设置: 设置表为空才插入(幂等), 含站点名称/校训/展厅标语/主题色 */
    private void initPortalSettings() {
        Long count = portalSettingMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        List<PortalSetting> settings =
                List.of(
                        buildSetting("siteName", "宁化一中数字化校史馆", "站点名称"),
                        buildSetting("motto", "明德 笃学 健体 报国", "校训"),
                        buildSetting("slogan", "百年学府 · 薪火相传", "展厅标语"),
                        buildSetting("theme", "red", "主题: red经典红/blue藏青蓝/green墨绿"));
        settings.forEach(portalSettingMapper::insert);
        log.info("初始化门户设置完成: 共{}项", settings.size());
    }

    /** 补充门户版式设置: layout=standard(标准版/magazine杂志版), 仅当该 key 不存在时插入 */
    private void initPortalLayoutSetting() {
        Long count = portalSettingMapper.countBySettingKey("layout");
        if (count != null && count > 0) {
            return;
        }
        portalSettingMapper.insert(
                buildSetting("layout", "standard", "版式: standard标准版/magazine杂志版"));
        log.info("初始化门户版式设置完成: layout=standard");
    }

    private PortalSetting buildSetting(String key, String value, String remark) {
        PortalSetting setting = new PortalSetting();
        setting.setSettingKey(key);
        setting.setSettingValue(value);
        setting.setRemark(remark);
        return setting;
    }

    /** 初始化 AI 探查词库: 词库表为空才插入(幂等), 覆盖七大板块, 全部启用 */
    private void initAiKeywords() {
        Long count = aiKeywordMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        Map<String, List<String>> sectionKeywords = new LinkedHashMap<>();
        sectionKeywords.put("HISTORY", List.of("校史", "建校", "连冈", "前身", "更名", "红色", "苏区"));
        sectionKeywords.put("TEACHER", List.of("教师", "名师", "教研", "课题", "公开课", "评优", "表彰"));
        sectionKeywords.put("MORAL", List.of("党建", "德育", "思政", "志愿", "文明校园"));
        sectionKeywords.put(
                "ACHIEVEMENT", List.of("高考", "中考", "竞赛", "获奖", "清华", "北大", "本科", "喜报", "成绩"));
        sectionKeywords.put("CULTURE", List.of("校园", "活动", "艺术节", "社团", "研学", "运动会", "文化节"));
        sectionKeywords.put("ALUMNI", List.of("校友", "捐资", "回访", "返校", "基金会"));
        sectionKeywords.put("FUTURE", List.of("规划", "建设", "二期", "扩建", "新校区"));
        int total = 0;
        for (Map.Entry<String, List<String>> entry : sectionKeywords.entrySet()) {
            for (String keyword : entry.getValue()) {
                AiKeyword aiKeyword = new AiKeyword();
                aiKeyword.setSectionCode(entry.getKey());
                aiKeyword.setKeyword(keyword);
                aiKeyword.setStatus(1);
                aiKeywordMapper.insert(aiKeyword);
                total++;
            }
        }
        log.info("初始化AI探查词库完成: 共{}个关键词", total);
    }

    /** 初始化 AI 探查来源: 来源表为空才插入(幂等), 预置两个真实 HTML 列表页来源 */
    private void initAiSources() {
        Long count = aiSourceMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        insertSource("ACHIEVEMENT", "宁化县政府·宁化要闻", "http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/");
        insertSource("CULTURE", "宁化县政府·政务公开", "http://www.fjnh.gov.cn/xxgk/");
        log.info("初始化AI探查来源完成: 共2个");
    }

    /** 幂等补齐默认项目的标准收资项，已有清单也能在升级后获得“大事记”等新增项目。 */
    private void initCollectItems() {
        PmProject project = projectMapper.selectFirstByIdAsc();
        if (project == null) {
            return;
        }
        Map<String, List<String>> sectionItems = new LinkedHashMap<>();
        sectionItems.put("HISTORY", List.of("建校文献", "历任校长名录", "校园老照片", "重大改革文件", "荣誉授牌记录"));
        sectionItems.put("TEACHER", List.of("名师名录", "特级教师材料", "教研成果汇编", "教师获奖记录"));
        sectionItems.put("MORAL", List.of("党建活动记录", "德育主题教育材料", "志愿服务档案"));
        sectionItems.put("ACHIEVEMENT", List.of("历年高考成绩", "竞赛获奖名录", "集体荣誉文件"));
        sectionItems.put("CULTURE", List.of("校园活动影像", "社团资料", "文化节记录"));
        sectionItems.put("ALUMNI", List.of("校友名录", "杰出校友事迹", "校友捐赠记录"));
        sectionItems.put("EVENT", List.of("重大事件文件", "事件时间线索", "事件人物名录", "事件影像资料", "公开报道存档"));
        sectionItems.put("FUTURE", List.of("发展规划文件", "二期建设方案"));
        int total = 0;
        for (Map.Entry<String, List<String>> entry : sectionItems.entrySet()) {
            for (String itemName : entry.getValue()) {
                Long exists =
                        collectItemMapper.countByProjectIdAndSectionCodeAndItemName(
                                project.getId(), entry.getKey(), itemName);
                if (exists != null && exists > 0) {
                    continue;
                }
                PmCollectItem item = new PmCollectItem();
                item.setProjectId(project.getId());
                item.setSectionCode(entry.getKey());
                item.setItemName(itemName);
                item.setRequired(1);
                item.setStatus(PmCollectItem.STATUS_MISSING);
                collectItemMapper.insert(item);
                total++;
            }
        }
        if (total > 0) {
            log.info("标准收资清单升级完成: 默认项目[{}]新增{}条收资项", project.getName(), total);
        }
    }

    /** 兼容已有数据库：补齐方案设计全过程事件台账。 */
    private void initOutlineEventTable() {
        jdbcTemplate.execute(
                """
                CREATE TABLE IF NOT EXISTS pm_outline_event (
                    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                    outline_id BIGINT NOT NULL COMMENT '纲要版本ID',
                    project_id BIGINT NOT NULL COMMENT '项目ID',
                    event_type VARCHAR(32) NOT NULL COMMENT '事件类型',
                    title VARCHAR(255) NOT NULL COMMENT '事件标题',
                    description TEXT DEFAULT NULL COMMENT '事件详情',
                    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
                    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
                    PRIMARY KEY (id),
                    KEY idx_outline_time (outline_id, create_time),
                    KEY idx_project (project_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='方案设计过程事件表'
                """);
    }

    private void insertSource(String sectionCode, String sourceName, String sourceUrl) {
        AiSource source = new AiSource();
        source.setSectionCode(sectionCode);
        source.setSourceName(sourceName);
        source.setSourceUrl(sourceUrl);
        source.setStatus(1);
        aiSourceMapper.insert(source);
    }
}
