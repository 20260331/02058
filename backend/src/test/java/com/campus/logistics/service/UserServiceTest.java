package com.campus.logistics.service;

import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.UserDTO;
import com.campus.logistics.entity.Role;
import com.campus.logistics.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    @DisplayName("测试分页查询用户")
    void testGetUsers() {
        PageResult<User> result = userService.getUsers(1, 10, null, null, null);

        assertNotNull(result);
        assertTrue(result.getTotal() > 0);
        assertFalse(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("测试分页查询用户-带关键词")
    void testGetUsersWithKeyword() {
        PageResult<User> result = userService.getUsers(1, 10, "admin", null, null);

        assertNotNull(result);
        assertTrue(result.getRecords().stream()
                .anyMatch(user -> user.getUsername().contains("admin")));
    }

    @Test
    @DisplayName("测试获取用户详情成功")
    void testGetUserByIdSuccess() {
        User user = userService.getUserById(1L);

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    @DisplayName("测试获取用户详情失败-用户不存在")
    void testGetUserByIdNotFound() {
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getUserById(99999L);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试创建用户成功")
    void testCreateUserSuccess() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("123456");
        dto.setRealName("测试用户");
        dto.setPhone("13800138000");
        dto.setEmail("test@example.com");
        dto.setStudentNo("2024002");
        dto.setRoleId(2);
        dto.setStatus(1);

        assertDoesNotThrow(() -> userService.createUser(dto));

        // 验证用户已创建
        PageResult<User> result = userService.getUsers(1, 10, "testuser", null, null);
        assertTrue(result.getRecords().stream()
                .anyMatch(user -> user.getUsername().equals("testuser")));
    }

    @Test
    @DisplayName("测试创建用户失败-用户名已存在")
    void testCreateUserFailedDuplicateUsername() {
        UserDTO dto = new UserDTO();
        dto.setUsername("admin");
        dto.setPassword("123456");
        dto.setRealName("重复用户");
        dto.setRoleId(2);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.createUser(dto);
        });

        assertEquals("用户名已存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新用户成功")
    void testUpdateUserSuccess() {
        // 先创建用户
        UserDTO createDto = new UserDTO();
        createDto.setUsername("updateuser");
        createDto.setPassword("123456");
        createDto.setRealName("更新前");
        createDto.setRoleId(2);
        userService.createUser(createDto);

        // 获取刚创建的用户ID
        PageResult<User> result = userService.getUsers(1, 10, "updateuser", null, null);
        Long userId = result.getRecords().get(0).getId();

        // 更新用户
        UserDTO updateDto = new UserDTO();
        updateDto.setUsername("updateuser");
        updateDto.setRealName("更新后");
        updateDto.setRoleId(2);

        assertDoesNotThrow(() -> userService.updateUser(userId, updateDto));

        // 验证更新
        User updatedUser = userService.getUserById(userId);
        assertEquals("更新后", updatedUser.getRealName());
    }

    @Test
    @DisplayName("测试删除用户成功")
    void testDeleteUserSuccess() {
        // 先创建用户
        UserDTO dto = new UserDTO();
        dto.setUsername("deleteuser");
        dto.setPassword("123456");
        dto.setRealName("待删除用户");
        dto.setRoleId(2);
        userService.createUser(dto);

        // 获取刚创建的用户ID
        PageResult<User> result = userService.getUsers(1, 10, "deleteuser", null, null);
        Long userId = result.getRecords().get(0).getId();

        // 删除用户
        assertDoesNotThrow(() -> userService.deleteUser(userId));

        // 验证用户已被逻辑删除
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getUserById(userId);
        });
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试删除用户失败-不能删除管理员")
    void testDeleteUserFailedCannotDeleteAdmin() {
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.deleteUser(1L);
        });

        assertEquals("不能删除管理员账号", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新用户状态")
    void testUpdateStatus() {
        assertDoesNotThrow(() -> userService.updateStatus(2L, 0));

        User user = userService.getUserById(2L);
        assertEquals(0, user.getStatus());
    }

    @Test
    @DisplayName("测试更新用户状态失败-不能禁用管理员")
    void testUpdateStatusFailedCannotDisableAdmin() {
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.updateStatus(1L, 0);
        });

        assertEquals("不能禁用管理员账号", exception.getMessage());
    }

    @Test
    @DisplayName("测试重置密码")
    void testResetPassword() {
        assertDoesNotThrow(() -> userService.resetPassword(2L));

        // 验证密码已重置（通过检查方法是否正常执行）
        User user = userService.getUserById(2L);
        assertNotNull(user);
    }

    @Test
    @DisplayName("测试获取角色列表")
    void testGetRoles() {
        List<Role> roles = userService.getRoles();

        assertNotNull(roles);
        assertEquals(6, roles.size());
        assertTrue(roles.stream().anyMatch(role -> role.getRoleCode().equals("ADMIN")));
        assertTrue(roles.stream().anyMatch(role -> role.getRoleCode().equals("STUDENT")));
    }
}
