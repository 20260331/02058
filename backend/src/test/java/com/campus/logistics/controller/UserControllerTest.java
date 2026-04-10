package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.UserDTO;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void testGetUsers() {
        PageResult<User> pageResult = new PageResult<>();
        pageResult.setRecords(List.of(new User()));
        pageResult.setTotal(1L);

        when(userService.getUsers(1, 10, null, null, null)).thenReturn(pageResult);

        Result<PageResult<User>> result = userController.getUsers(1, 10, null, null, null);

        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getRecords().size());
        verify(userService, times(1)).getUsers(1, 10, null, null, null);
    }

    @Test
    void testGetUserById() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        when(userService.getUserById(1L)).thenReturn(user);

        Result<User> result = userController.getUserById(1L);

        assertEquals(200, result.getCode());
        assertEquals("testuser", result.getData().getUsername());
        verify(userService, times(1)).getUserById(1L);
    }

    @Test
    void testCreateUser() {
        UserDTO dto = new UserDTO();
        dto.setUsername("newuser");
        dto.setPassword("123456");

        doNothing().when(userService).createUser(dto);

        Result<Void> result = userController.createUser(dto);

        assertEquals(200, result.getCode());
        assertEquals("创建成功", result.getMessage());
        verify(userService, times(1)).createUser(dto);
    }

    @Test
    void testUpdateUser() {
        UserDTO dto = new UserDTO();
        dto.setRealName("Updated Name");

        doNothing().when(userService).updateUser(1L, dto);

        Result<Void> result = userController.updateUser(1L, dto);

        assertEquals(200, result.getCode());
        assertEquals("更新成功", result.getMessage());
        verify(userService, times(1)).updateUser(1L, dto);
    }

    @Test
    void testDeleteUser() {
        doNothing().when(userService).deleteUser(1L);

        Result<Void> result = userController.deleteUser(1L);

        assertEquals(200, result.getCode());
        assertEquals("删除成功", result.getMessage());
        verify(userService, times(1)).deleteUser(1L);
    }
}