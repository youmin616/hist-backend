package com.nhyz.xsg.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.entity.po.AiKeyword;
import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.mapper.PmCollectItemMapper;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.AiKeywordMapper;
import com.nhyz.xsg.mapper.AiSourceMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.mapper.PortalSettingMapper;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 内置数据初始化: 首次启动插入内置角色、admin 账号、七大板块、默认项目与门户设置。
 * 所有初始化均为幂等: 对应表已有数据则跳过, 保证重复启动不会产生重复种子数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysRoleMapper roleMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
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
        initDefaultProject();
        initPortalSettings();
        initPortalLayoutSetting();
        initLibMaterialEditionColumn();
        initAiKeywords();
        initAiSources();
        initCollectItems();
    }

    /** 兼容老库: lib_material 增加校庆届别 edition 列(不存在才 ALTER) */
    private void initLibMaterialEditionColumn() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'lib_material' AND COLUMN_NAME = 'edition'",
                Integer.class);
        if (count != null && count == 0) {
            jdbcTemplate.execute("ALTER TABLE lib_material ADD COLUMN edition VARCHAR(32) DEFAULT NULL COMMENT '校庆届别(仅校庆分类使用)' AFTER year");
            log.info("lib_material 已补充 edition 列");
        }
        // 案例库字段: 版式/结构/亮点
        addColumnIfMissing("lib_material", "layout_style", "VARCHAR(64) DEFAULT NULL COMMENT '案例版式'");
        addColumnIfMissing("lib_material", "structure_desc", "VARCHAR(500) DEFAULT NULL COMMENT '案例结构'");
        addColumnIfMissing("lib_material", "highlights", "VARCHAR(500) DEFAULT NULL COMMENT '案例亮点'");
        // AI 素材结构化线索字段: 人物/事件/年份(NER 提取)
        addColumnIfMissing("ai_material", "persons", "VARCHAR(500) DEFAULT NULL COMMENT '人物线索(逗号分隔)'");
        addColumnIfMissing("ai_material", "events", "VARCHAR(500) DEFAULT NULL COMMENT '事件线索(逗号分隔)'");
        addColumnIfMissing("ai_material", "years", "VARCHAR(128) DEFAULT NULL COMMENT '年份线索(逗号分隔)'");
        // 预算审批状态
        addColumnIfMissing("pm_project", "budget_status", "VARCHAR(16) NOT NULL DEFAULT 'EDITING' COMMENT '预算审批状态'");
    }

    /** 通用补列: 列不存在才 ALTER TABLE ADD COLUMN */
    private void addColumnIfMissing(String table, String column, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, table, column);
        if (count != null && count == 0) {
            jdbcTemplate.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + ddl);
            log.info("{} 已补充 {} 列", table, column);
        }
    }

    /** 初始化内置角色: 角色表为空才插入(幂等), 含 ADMIN/AUDITOR/EDITOR/VIEWER 四种 */
    private void initRoles() {
        Long count = roleMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        List<SysRole> roles = List.of(
                buildRole("ADMIN", "超级管理员", "拥有系统全部权限"),
                buildRole("AUDITOR", "审核管理员", "负责内容审核"),
                buildRole("EDITOR", "板块编辑员", "负责板块内容编辑"),
                buildRole("VIEWER", "只读观察员", "仅可查看")
        );
        roles.forEach(roleMapper::insert);
        log.info("初始化内置角色完成: ADMIN/AUDITOR/EDITOR/VIEWER");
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
        SysRole adminRole = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, "ADMIN"));
        if (adminRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(admin.getId());
            userRole.setRoleId(adminRole.getId());
            userRoleMapper.insert(userRole);
        }
        log.info("初始化管理员账号完成: admin/admin123");
    }

    /** 初始化内容板块: 板块表为空才插入(幂等), 共七大板块, 按 sort 控制展示顺序 */
    private void initSections() {
        Long count = sectionMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        List<SecSection> sections = List.of(
                buildSection("HISTORY", "历史沿革", 1),
                buildSection("TEACHER", "师资队伍", 2),
                buildSection("MORAL", "德育党建", 3),
                buildSection("ACHIEVEMENT", "办学成果", 4),
                buildSection("CULTURE", "校园文化", 5),
                buildSection("ALUMNI", "校友风采", 6),
                buildSection("FUTURE", "未来规划", 7)
        );
        sections.forEach(sectionMapper::insert);
        log.info("初始化板块完成: 共{}个", sections.size());
    }

    private SecSection buildSection(String code, String name, int sort) {
        SecSection section = new SecSection();
        section.setCode(code);
        section.setName(name);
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
        List<PortalSetting> settings = List.of(
                buildSetting("siteName", "宁化一中数字化校史馆", "站点名称"),
                buildSetting("motto", "明德 笃学 健体 报国", "校训"),
                buildSetting("slogan", "百年学府 · 薪火相传", "展厅标语"),
                buildSetting("theme", "red", "主题: red经典红/blue藏青蓝/green墨绿")
        );
        settings.forEach(portalSettingMapper::insert);
        log.info("初始化门户设置完成: 共{}项", settings.size());
    }

    /** 补充门户版式设置: layout=standard(标准版/magazine杂志版), 仅当该 key 不存在时插入 */
    private void initPortalLayoutSetting() {
        Long count = portalSettingMapper.selectCount(new LambdaQueryWrapper<PortalSetting>()
                .eq(PortalSetting::getSettingKey, "layout"));
        if (count != null && count > 0) {
            return;
        }
        portalSettingMapper.insert(buildSetting("layout", "standard", "版式: standard标准版/magazine杂志版"));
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
        sectionKeywords.put("ACHIEVEMENT", List.of("高考", "中考", "竞赛", "获奖", "清华", "北大", "本科", "喜报", "成绩"));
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

    /** 初始化收资清单: 清单表为空且默认项目存在时(幂等), 为默认项目各板块预置标准收资项 */
    private void initCollectItems() {
        Long count = collectItemMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        PmProject project = projectMapper.selectOne(new LambdaQueryWrapper<PmProject>()
                .orderByAsc(PmProject::getId).last("LIMIT 1"));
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
        sectionItems.put("FUTURE", List.of("发展规划文件", "二期建设方案"));
        int total = 0;
        for (Map.Entry<String, List<String>> entry : sectionItems.entrySet()) {
            for (String itemName : entry.getValue()) {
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
        log.info("初始化收资清单完成: 默认项目[{}]共{}条收资项", project.getName(), total);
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
