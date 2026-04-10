package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.AnnouncementDTO;
import com.campus.logistics.entity.Announcement;
import com.campus.logistics.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@Tag(name = "公告通知", description = "公告发布、管理、置顶等接口")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    @Operation(summary = "分页查询公告", description = "根据条件分页查询公告列表")
    public Result<PageResult<Announcement>> getAnnouncements(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "类型（1-通知，2-公告，3-新闻）") @RequestParam(required = false) Integer type,
            @Parameter(description = "状态（0-草稿，1-已发布，2-已下架）") @RequestParam(required = false) Integer status,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        return Result.success(announcementService.getAnnouncements(page, size, type, status, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取公告详情", description = "根据公告ID获取详细信息")
    public Result<Announcement> getAnnouncementById(@Parameter(description = "公告ID") @PathVariable Long id) {
        return Result.success(announcementService.getAnnouncementById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建公告", description = "创建新公告（管理员权限）")
    public Result<Void> createAnnouncement(@Valid @RequestBody AnnouncementDTO dto) {
        announcementService.createAnnouncement(dto);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新公告", description = "更新指定公告内容（管理员权限）")
    public Result<Void> updateAnnouncement(@Parameter(description = "公告ID") @PathVariable Long id,
                                           @Valid @RequestBody AnnouncementDTO dto) {
        announcementService.updateAnnouncement(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除公告", description = "删除指定公告（管理员权限）")
    public Result<Void> deleteAnnouncement(@Parameter(description = "公告ID") @PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "发布/下架公告", description = "发布或下架指定公告（管理员权限）")
    public Result<Void> publishAnnouncement(@Parameter(description = "公告ID") @PathVariable Long id,
                                            @Parameter(description = "true-发布，false-下架") @RequestParam boolean publish) {
        announcementService.publishAnnouncement(id, publish);
        return Result.success(publish ? "发布成功" : "下架成功", null);
    }

    @PutMapping("/{id}/top")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "置顶/取消置顶", description = "切换公告置顶状态（管理员权限）")
    public Result<Void> toggleTop(@Parameter(description = "公告ID") @PathVariable Long id) {
        announcementService.toggleTop(id);
        return Result.success("操作成功", null);
    }
}
