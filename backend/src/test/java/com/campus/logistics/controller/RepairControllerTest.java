package com.campus.logistics.controller;

import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.RepairFeedbackDTO;
import com.campus.logistics.dto.RepairOrderDTO;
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
class RepairControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试分页查询报修工单")
    void testGetOrders() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/repairs")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @DisplayName("测试提交报修成功")
    void testCreateOrderSuccess() throws Exception {
        String token = obtainAccessToken("student", "123456");

        RepairOrderDTO dto = new RepairOrderDTO();
        dto.setRepairTypeId(1);
        dto.setTitle("水管漏水");
        dto.setDescription("卫生间水管漏水严重");
        dto.setLocation("1号楼101室");

        mockMvc.perform(post("/api/repairs")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("报修提交成功"));
    }

    @Test
    @DisplayName("测试提交报修失败-参数校验")
    void testCreateOrderValidation() throws Exception {
        String token = obtainAccessToken("student", "123456");

        RepairOrderDTO dto = new RepairOrderDTO();
        dto.setTitle("");
        dto.setLocation("");

        mockMvc.perform(post("/api/repairs")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试分配处理人-管理员权限")
    void testAssignOrderWithAdminRole() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        // 先创建一个报修工单
        createRepairOrder();

        mockMvc.perform(put("/api/repairs/1/assign")
                        .header("Authorization", "Bearer " + token)
                        .param("handlerId", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("分配成功"));
    }

    @Test
    @DisplayName("测试分配处理人-维修人员权限")
    void testAssignOrderWithRepairRole() throws Exception {
        String token = obtainAccessToken("repair", "123456");

        mockMvc.perform(put("/api/repairs/1/assign")
                        .header("Authorization", "Bearer " + token)
                        .param("handlerId", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("测试分配处理人-无权限")
    void testAssignOrderWithoutPermission() throws Exception {
        String token = obtainAccessToken("student", "123456");

        mockMvc.perform(put("/api/repairs/1/assign")
                        .header("Authorization", "Bearer " + token)
                        .param("handlerId", "4"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("测试完成报修")
    void testCompleteOrder() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/repairs/1/complete")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("完成成功"));
    }

    @Test
    @DisplayName("测试取消报修")
    void testCancelOrder() throws Exception {
        String token = obtainAccessToken("student", "123456");

        mockMvc.perform(put("/api/repairs/1/cancel")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("取消成功"));
    }

    @Test
    @DisplayName("测试提交评价")
    void testSubmitFeedback() throws Exception {
        String token = obtainAccessToken("student", "123456");

        RepairFeedbackDTO dto = new RepairFeedbackDTO();
        dto.setRating(5);
        dto.setContent("服务很好，维修及时");

        mockMvc.perform(post("/api/repairs/1/feedback")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("评价提交成功"));
    }

    @Test
    @DisplayName("测试获取报修类型")
    void testGetTypes() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/repairs/types")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(6));
    }

    @Test
    @DisplayName("测试获取报修趋势-管理员权限")
    void testGetMonthlyTrendWithAdminRole() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/repairs/statistics/trend")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("测试获取报修趋势-无权限")
    void testGetMonthlyTrendWithoutPermission() throws Exception {
        String token = obtainAccessToken("student", "123456");

        mockMvc.perform(get("/api/repairs/statistics/trend")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private void createRepairOrder() throws Exception {
        String token = obtainAccessToken("student", "123456");

        RepairOrderDTO dto = new RepairOrderDTO();
        dto.setRepairTypeId(1);
        dto.setTitle("测试报修");
        dto.setDescription("测试描述");
        dto.setLocation("测试地点");

        mockMvc.perform(post("/api/repairs")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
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
