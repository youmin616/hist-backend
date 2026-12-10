package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.vo.ProjectPageVO;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.PmWorkLogMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysOperationLogMapper;
import com.nhyz.xsg.mapper.VisitLogMapper;
import com.nhyz.xsg.service.business.PmAccessService;
import com.nhyz.xsg.service.business.PmBudgetItemService;
import com.nhyz.xsg.service.business.PmTaskService;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 线上旧库与旧别名兼容回归测试。 */
class ProductionCompatibilityTest {

    @Test
    void projectPageSupportsLowercaseUsedTotalAndNullAmount() {
        PmProjectMapper projectMapper = mock(PmProjectMapper.class);
        PmBudgetItemMapper budgetMapper = mock(PmBudgetItemMapper.class);
        PmTaskMapper taskMapper = mock(PmTaskMapper.class);
        PmAccessService accessService = mock(PmAccessService.class);
        PmProjectServiceImpl service =
                new PmProjectServiceImpl(
                        mock(PmBudgetItemService.class),
                        mock(PmTaskService.class),
                        mock(PmOutlineDocMapper.class),
                        taskMapper,
                        budgetMapper,
                        mock(PmWorkLogMapper.class),
                        mock(PmProjectMemberMapper.class),
                        accessService);
        ReflectionTestUtils.setField(service, "baseMapper", projectMapper);
        when(accessService.visibleProjectIds()).thenReturn(List.of(1L));

        PmProject project = new PmProject();
        project.setId(1L);
        project.setName("线上兼容项目");
        Page<PmProject> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(project));
        when(projectMapper.selectVisiblePage(any(Page.class), anyList(), isNull(), isNull()))
                .thenReturn(page);
        when(taskMapper.countGroupByProject(any(), any())).thenReturn(List.of());

        Map<String, Object> row = new HashMap<>();
        row.put("pid", 1L);
        row.put("usedtotal", new BigDecimal("12000.50"));
        when(budgetMapper.sumUsedByProjectIds(anyList())).thenReturn(List.of(row));

        Page<ProjectPageVO> result = service.pageQuery(1, 10, null, null);

        assertEquals(new BigDecimal("12000.50"), result.getRecords().get(0).getBudgetUsedTotal());
    }

    @Test
    void visitTrendSkipsNullDateAndSupportsLowercaseAlias() {
        VisitLogMapper visitLogMapper = mock(VisitLogMapper.class);
        StatServiceImpl service =
                new StatServiceImpl(
                        visitLogMapper,
                        mock(SysOperationLogMapper.class),
                        mock(SecContentMapper.class),
                        mock(SecSectionMapper.class),
                        mock(LibMaterialMapper.class),
                        mock(ColSubmissionMapper.class),
                        mock(AiMaterialMapper.class),
                        mock(PmTaskMapper.class));

        Map<String, Object> nullRow = new HashMap<>();
        nullRow.put("visitDate", null);
        nullRow.put("count", 1L);
        Map<String, Object> validRow = new HashMap<>();
        validRow.put("visitdate", java.sql.Date.valueOf("2026-12-02"));
        validRow.put("count", 2L);
        when(visitLogMapper.selectVisitTrend(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(nullRow, validRow));

        var result = service.visitTrend(3, "2026-12-01", "2026-12-03");

        assertEquals(3, result.size());
        assertEquals(0L, result.get(0).getCount());
        assertEquals(2L, result.get(1).getCount());
        assertEquals(0L, result.get(2).getCount());
    }
}
