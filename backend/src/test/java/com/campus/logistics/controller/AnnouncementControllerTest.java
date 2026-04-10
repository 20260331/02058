package com.campus.logistics.controller;

import com.campus.logistics.dto.AnnouncementDTO;
import com.campus.logistics.dto.LoginRequest;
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
class AnnouncementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试分页查询公告")
    void testGetAnnouncements() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/announcements")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    @DisplayName("测试获取公告详情")
    void testGetAnnouncementById() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(get("/api/announcements/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").exists());
    }

    @Test
    @DisplayName("测试创建公告成功-管理员权限")
    void testCreateAnnouncementSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setTitle("测试公告");
        dto.setContent("这是测试公告内容");
        dto.setType(1);
        dto.setIsTop(0);

        mockMvc.perform(post("/api/announcements")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("测试创建公告失败-无权限")
    void testCreateAnnouncementWithoutPermission() throws Exception {
        String token = obtainAccessToken("student", "123456");

        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setTitle("测试公告");
        dto.setContent("这是测试公告内容");
        dto.setType(1);

        mockMvc.perform(post("/api/announcements")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("测试更新公告成功")
    void testUpdateAnnouncementSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setTitle("更新后的公告");
        dto.setContent("这是更新后的公告内容");
        dto.setType(1);
        dto.setIsTop(0);

        mockMvc.perform(put("/api/announcements/1")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("测试删除公告成功")
    void testDeleteAnnouncementSuccess() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        // 先创建公告
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setTitle("待删除公告");
        dto.setContent("这是待删除的公告内容");
        dto.setType(1);

        mockMvc.perform(post("/api/announcements")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        // 删除公告
        mockMvc.perform(delete("/api/announcements/3")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("测试发布公告")
    void testPublishAnnouncement() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/announcements/1/publish")
                        .header("Authorization", "Bearer " + token)
                        .param("publish", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("发布成功"));
    }

    @Test
    @DisplayName("测试下架公告")
    void testUnpublishAnnouncement() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/announcements/1/publish")
                        .header("Authorization", "Bearer " + token)
                        .param("publish", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("下架成功"));
    }

    @Test
    @DisplayName("测试置顶公告")
    void testToggleTop() throws Exception {
        String token = obtainAccessToken("admin", "admin123");

        mockMvc.perform(put("/api/announcements/1/top")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));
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
