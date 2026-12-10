package com.nhyz.xsg.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.security.LoginUser;
import com.nhyz.xsg.service.entity.SysRoleService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/** 角色查询权限回归测试。 */
class RoleControllerTest {

    private final SysRoleService roleService = mock(SysRoleService.class);
    private final RoleController controller = new RoleController(roleService);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void viewerCannotReadRoleListOrPage() {
        login("VIEWER");

        BizException listException = assertThrows(BizException.class, controller::list);
        BizException pageException =
                assertThrows(BizException.class, () -> controller.page(1, 10, null));

        assertEquals(403, listException.getCode());
        assertEquals(403, pageException.getCode());
        verifyNoInteractions(roleService);
    }

    @Test
    void adminCanReadRoleListAndPage() {
        login("ADMIN");
        when(roleService.listEnabled()).thenReturn(List.of());
        when(roleService.pageQuery(1, 10, null)).thenReturn(new Page<>());

        assertDoesNotThrow(controller::list);
        assertDoesNotThrow(() -> controller.page(1, 10, null));

        verify(roleService).listEnabled();
        verify(roleService).pageQuery(1, 10, null);
    }

    private void login(String role) {
        LoginUser user = new LoginUser();
        user.setRoles(List.of(role));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
