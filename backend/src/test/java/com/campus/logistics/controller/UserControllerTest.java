package com.campus.logistics.controller;

import com.campus.logistics.BaseTest;
import com.campus.logistics.dto.UserDTO;
import com.campus.logistics.util.TestJwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@BaseTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestJwtUtils testJwtUtils;

    @Test
    public void testGetUsers_WithoutAuth() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetUsers_WithAdminAuth() throws Exception {
        String token = testJwtUtils.generateAdminToken();
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    public void testGetRoles_WithAdminAuth() throws Exception {
        String token = testJwtUtils.generateAdminToken();
        mockMvc.perform(get("/api/users/roles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    public void testCreateUser_WithAdminAuth() throws Exception {
        String token = testJwtUtils.generateAdminToken();
        UserDTO dto = new UserDTO();
        dto.setUsername("newuser");
        dto.setRealName("New User");
        dto.setPhone("13800138000");
        dto.setRoleId(2);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    public void testDeleteUser_WithoutAdminAuth() throws Exception {
        String token = testJwtUtils.generateStudentToken();
        mockMvc.perform(delete("/api/users/2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testDeleteUser_WithAdminAuth() throws Exception {
        String token = testJwtUtils.generateAdminToken();
        mockMvc.perform(delete("/api/users/2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    public void testGetUserById_WithAdminAuth() throws Exception {
        String token = testJwtUtils.generateAdminToken();
        mockMvc.perform(get("/api/users/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"));
    }
}
