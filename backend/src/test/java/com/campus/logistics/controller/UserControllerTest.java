package com.campus.logistics.controller;

import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.UserDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试分页查询用户-管理员权限")
    void testGetUsersWithAdminRole() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    @DisplayName("测试分页查询用户-无权限")
    void testGetUsersWithoutPermission() throws Exception {
        String token = obtainAccessToken("student", "123456");

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("测试获取用户详情")
    void testGetUserById() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/users/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"));
    }

    @Test
    @DisplayName("测试获取用户详情-用户不存在")
    void testGetUserByIdNotFound() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/users/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @DisplayName("测试创建用户成功")
    void testCreateUserSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        UserDTO dto = new UserDTO();
        dto.setUsername("newuser");
        dto.setPassword("123456");
        dto.setRealName("新用户");
        dto.setPhone("13800138000");
        dto.setEmail("newuser@example.com");
        dto.setStudentNo("2024002");
        dto.setRoleId(2);
        dto.setStatus(1);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("测试创建用户失败-用户名已存在")
    void testCreateUserFailedDuplicateUsername() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        UserDTO dto = new UserDTO();
        dto.setUsername("admin");
        dto.setPassword("123456");
        dto.setRealName("重复用户");
        dto.setRoleId(2);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }

    @Test
    @DisplayName("测试更新用户成功")
    void testUpdateUserSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        // 先创建一个新用户
        UserDTO createDto = new UserDTO();
        createDto.setUsername("updateuser");
        createDto.setPassword("123456");
        createDto.setRealName("更新前");
        createDto.setRoleId(2);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk());

        // 更新用户
        UserDTO updateDto = new UserDTO();
        updateDto.setUsername("updateuser");
        updateDto.setRealName("更新后");
        updateDto.setRoleId(2);

        mockMvc.perform(put("/api/users/7")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("测试删除用户成功")
    void testDeleteUserSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        // 先创建一个新用户
        UserDTO dto = new UserDTO();
        dto.setUsername("deleteuser");
        dto.setPassword("123456");
        dto.setRealName("待删除用户");
        dto.setRoleId(2);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        // 删除用户
        mockMvc.perform(delete("/api/users/7")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("测试删除用户失败-不能删除管理员")
    void testDeleteUserFailedCannotDeleteAdmin() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(delete("/api/users/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("不能删除管理员账号"));
    }

    @Test
    @DisplayName("测试更新用户状态")
    void testUpdateStatus() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/users/2/status")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("状态更新成功"));
    }

    @Test
    @DisplayName("测试重置密码")
    void testResetPassword() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/users/2/reset-password")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("密码重置成功，新密码为123456"));
    }

    @Test
    @DisplayName("测试获取角色列表")
    void testGetRoles() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/users/roles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(6));
    }

    private String obtainAccessToken(String username, String password) throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).path("data").path("token").asText();
    }
}
