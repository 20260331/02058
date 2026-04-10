package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.LoginResponse;
import com.campus.logistics.dto.PasswordRequest;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void testLogin() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("admin123");

        LoginResponse response = LoginResponse.builder()
                .token("test-token")
                .userId(1L)
                .build();

        when(authService.login(request)).thenReturn(response);

        Result<LoginResponse> result = authController.login(request);

        assertEquals(200, result.getCode());
        assertEquals(response, result.getData());
        verify(authService, times(1)).login(request);
    }

    @Test
    void testLogout() {
        Result<Void> result = authController.logout();

        assertEquals(200, result.getCode());
        assertEquals("登出成功", result.getMessage());
    }

    @Test
    void testGetCurrentUserInfo() {
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");

        when(authService.getCurrentUserInfo()).thenReturn(user);

        Result<User> result = authController.getCurrentUserInfo();

        assertEquals(200, result.getCode());
        assertEquals(user, result.getData());
        verify(authService, times(1)).getCurrentUserInfo();
    }

    @Test
    void testChangePassword() {
        PasswordRequest request = new PasswordRequest();
        request.setOldPassword("123456");
        request.setNewPassword("654321");

        doNothing().when(authService).changePassword(request);

        Result<Void> result = authController.changePassword(request);

        assertEquals(200, result.getCode());
        assertEquals("密码修改成功", result.getMessage());
        verify(authService, times(1)).changePassword(request);
    }
}