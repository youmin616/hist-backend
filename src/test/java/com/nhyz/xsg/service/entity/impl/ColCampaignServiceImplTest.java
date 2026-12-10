package com.nhyz.xsg.service.entity.impl;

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
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.ColCampaignMapper;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.security.LoginUser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/** 征集活动后台查询权限回归测试。 */
class ColCampaignServiceImplTest {

    private final ColCampaignMapper campaignMapper = mock(ColCampaignMapper.class);
    private final ColCampaignServiceImpl service =
            new ColCampaignServiceImpl(mock(ColSubmissionMapper.class), mock(SysFileMapper.class));

    ColCampaignServiceImplTest() {
        ReflectionTestUtils.setField(service, "baseMapper", campaignMapper);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void viewerAndInternalAuditorCannotReadCampaignPage() {
        login("VIEWER");
        BizException viewerException =
                assertThrows(BizException.class, () -> service.pageQuery(1, 10, null, null));
        login("INTERNAL_AUDITOR");
        BizException auditorException =
                assertThrows(BizException.class, () -> service.pageQuery(1, 10, null, null));

        assertEquals(403, viewerException.getCode());
        assertEquals(403, auditorException.getCode());
        verifyNoInteractions(campaignMapper);
    }

    @Test
    void adminAndExternalAuditorCanReadCampaignPage() {
        when(campaignMapper.selectPageByCondition(any(Page.class), isNull(), isNull()))
                .thenReturn(new Page<>());

        login("ADMIN");
        assertDoesNotThrow(() -> service.pageQuery(1, 10, null, null));
        login("EXTERNAL_AUDITOR");
        assertDoesNotThrow(() -> service.pageQuery(1, 10, null, null));

        verify(campaignMapper, times(2)).selectPageByCondition(any(Page.class), isNull(), isNull());
    }

    @Test
    void publicCampaignPageRemainsAvailableWithoutManagementRole() {
        when(campaignMapper.selectPageByCondition(
                        any(Page.class), isNull(), eq(ColCampaign.STATUS_PUBLISHED)))
                .thenReturn(new Page<>());
        login("VIEWER");

        assertDoesNotThrow(() -> service.publicPageQuery(1, 10));

        verify(campaignMapper)
                .selectPageByCondition(any(Page.class), isNull(), eq(ColCampaign.STATUS_PUBLISHED));
    }

    private void login(String role) {
        LoginUser user = new LoginUser();
        user.setRoles(List.of(role));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
