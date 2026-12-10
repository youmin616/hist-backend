package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.vo.ContentDetailVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecContentVersionMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.LoginUser;
import com.nhyz.xsg.service.business.SensitiveContentService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/** 板块内容查询角色与板块授权回归测试。 */
class SecContentServiceImplTest {

    private final SecContentMapper contentMapper = mock(SecContentMapper.class);
    private final SecSectionMapper sectionMapper = mock(SecSectionMapper.class);
    private final SecContentServiceImpl service =
            new SecContentServiceImpl(
                    sectionMapper,
                    mock(SecContentVersionMapper.class),
                    mock(SysUserMapper.class),
                    mock(SysFileMapper.class),
                    mock(SensitiveContentService.class));

    SecContentServiceImplTest() {
        ReflectionTestUtils.setField(service, "baseMapper", contentMapper);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void nonEditorRolesCannotReadContentPage() {
        for (String role : List.of("VIEWER", "EXTERNAL_AUDITOR", "INTERNAL_AUDITOR")) {
            login(role, "HISTORY");
            BizException exception =
                    assertThrows(
                            BizException.class,
                            () -> service.pageQuery(1, 10, null, null, null, null));
            assertEquals(403, exception.getCode());
        }

        verifyNoInteractions(contentMapper);
    }

    @Test
    void adminAndFullEditorCanReadAllSections() {
        when(contentMapper.selectPageByCondition(
                        any(Page.class), isNull(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(new Page<>());

        login("ADMIN");
        assertDoesNotThrow(() -> service.pageQuery(1, 10, null, null, null, null));
        login("FULL_EDITOR", "HISTORY");
        assertDoesNotThrow(() -> service.pageQuery(1, 10, null, null, null, null));

        verify(contentMapper, times(2))
                .selectPageByCondition(
                        any(Page.class), isNull(), isNull(), isNull(), isNull(), isNull());
    }

    @Test
    void sectionEditorPageIsRestrictedToAuthorizedSections() {
        SecSection section = section(1L, "HISTORY");
        when(sectionMapper.selectByCodes(List.of("HISTORY"))).thenReturn(List.of(section));
        when(contentMapper.selectPageByCondition(
                        any(Page.class), eq(List.of(1L)), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(new Page<>());
        login("SECTION_EDITOR", "HISTORY");

        assertDoesNotThrow(() -> service.pageQuery(1, 10, null, null, null, null));

        verify(contentMapper)
                .selectPageByCondition(
                        any(Page.class), eq(List.of(1L)), isNull(), isNull(), isNull(), isNull());
    }

    @Test
    void sectionEditorCannotQueryAnotherSectionPage() {
        when(sectionMapper.selectById(2L)).thenReturn(section(2L, "ALUMNI"));
        login("SECTION_EDITOR", "HISTORY");

        BizException exception =
                assertThrows(
                        BizException.class, () -> service.pageQuery(1, 10, 2L, null, null, null));

        assertEquals(403, exception.getCode());
        verifyNoInteractions(contentMapper);
    }

    @Test
    void sectionEditorCannotReadAnotherSectionDetail() {
        SecContent content = content(99L, 2L);
        when(contentMapper.selectById(99L)).thenReturn(content);
        when(sectionMapper.selectById(2L)).thenReturn(section(2L, "ALUMNI"));
        login("SECTION_EDITOR", "HISTORY");

        BizException exception = assertThrows(BizException.class, () -> service.detail(99L));

        assertEquals(403, exception.getCode());
    }

    @Test
    void sectionEditorCanReadAuthorizedSectionDetail() {
        SecContent content = content(1L, 1L);
        when(contentMapper.selectById(1L)).thenReturn(content);
        when(sectionMapper.selectById(1L)).thenReturn(section(1L, "HISTORY"));
        login("SECTION_EDITOR", "HISTORY");

        ContentDetailVO result = service.detail(1L);

        assertEquals("HISTORY", result.getSectionCode());
    }

    private SecSection section(Long id, String code) {
        SecSection section = new SecSection();
        section.setId(id);
        section.setCode(code);
        return section;
    }

    private SecContent content(Long id, Long sectionId) {
        SecContent content = new SecContent();
        content.setId(id);
        content.setSectionId(sectionId);
        return content;
    }

    private void login(String role, String... sections) {
        LoginUser user = new LoginUser();
        user.setRoles(List.of(role));
        user.setSections(List.of(sections));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
