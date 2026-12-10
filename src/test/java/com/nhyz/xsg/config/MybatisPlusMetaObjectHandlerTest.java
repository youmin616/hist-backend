package com.nhyz.xsg.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.nhyz.xsg.entity.po.PmOutlineEvent;
import com.nhyz.xsg.entity.po.PmWorkLog;
import com.nhyz.xsg.entity.po.PortalPage;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

/** FieldFill 审计时间自动填充回归测试。 */
class MybatisPlusMetaObjectHandlerTest {

    private final MybatisPlusMetaObjectHandler handler = new MybatisPlusMetaObjectHandler();

    @BeforeAll
    static void initializeTableMetadata() {
        MapperBuilderAssistant assistant =
                new MapperBuilderAssistant(new MybatisConfiguration(), "field-fill-test");
        TableInfoHelper.initTableInfo(assistant, PmOutlineEvent.class);
        TableInfoHelper.initTableInfo(assistant, PmWorkLog.class);
        TableInfoHelper.initTableInfo(assistant, PortalPage.class);
    }

    @Test
    void fillsCreateTimeForOutlineEventWorkLogAndPortalPage() {
        for (Object entity : List.of(new PmOutlineEvent(), new PmWorkLog(), new PortalPage())) {
            MetaObject metaObject = SystemMetaObject.forObject(entity);

            handler.insertFill(metaObject);

            assertNotNull(metaObject.getValue("createTime"), entity.getClass().getSimpleName());
        }
    }

    @Test
    void fillsPortalPageUpdateTimeWithoutChangingCreateTime() {
        PortalPage page = new PortalPage();
        MetaObject metaObject = SystemMetaObject.forObject(page);
        handler.insertFill(metaObject);
        LocalDateTime created = page.getCreateTime();
        page.setUpdateTime(null);

        handler.updateFill(metaObject);

        assertEquals(created, page.getCreateTime());
        assertNotNull(page.getUpdateTime());
    }

    @Test
    void preservesExplicitlySuppliedCreateTime() {
        PmWorkLog log = new PmWorkLog();
        LocalDateTime supplied = LocalDateTime.of(2026, 12, 9, 1, 0);
        log.setCreateTime(supplied);

        handler.insertFill(SystemMetaObject.forObject(log));

        assertEquals(supplied, log.getCreateTime());
    }
}
