package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.DormApplicationDTO;
import com.campus.logistics.entity.DormApplication;
import com.campus.logistics.entity.DormBuilding;
import com.campus.logistics.entity.DormRoom;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.DormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dorms")
@RequiredArgsConstructor
@Tag(name = "宿舍管理", description = "宿舍楼、房间、调宿申请等接口")
public class DormController {

    private final DormService dormService;

    @GetMapping("/buildings")
    @Operation(summary = "获取宿舍楼列表", description = "获取所有宿舍楼列表")
    public Result<List<DormBuilding>> getBuildings() {
        return Result.success(dormService.getBuildings());
    }

    @GetMapping("/rooms")
    @Operation(summary = "分页查询房间", description = "根据条件分页查询宿舍房间列表")
    public Result<PageResult<DormRoom>> getRooms(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "宿舍楼ID") @RequestParam(required = false) Integer buildingId,
            @Parameter(description = "楼层") @RequestParam(required = false) Integer floor,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        return Result.success(dormService.getRooms(page, size, buildingId, floor, status, keyword));
    }

    @GetMapping("/rooms/{id}")
    @Operation(summary = "获取房间详情", description = "根据房间ID获取详细信息")
    public Result<DormRoom> getRoomById(@Parameter(description = "房间ID") @PathVariable Long id) {
        return Result.success(dormService.getRoomById(id));
    }

    @GetMapping("/rooms/available")
    @Operation(summary = "获取可用房间", description = "获取所有可入住的空房间列表")
    public Result<List<DormRoom>> getAvailableRooms() {
        return Result.success(dormService.getAvailableRooms());
    }

    @PostMapping("/rooms")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    @Operation(summary = "创建房间", description = "创建新的宿舍房间（管理员/宿管权限）")
    public Result<Void> createRoom(@Valid @RequestBody DormRoom room) {
        dormService.createRoom(room);
        return Result.success("创建成功", null);
    }

    @PutMapping("/rooms/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    @Operation(summary = "更新房间", description = "更新指定房间信息（管理员/宿管权限）")
    public Result<Void> updateRoom(@Parameter(description = "房间ID") @PathVariable Long id,
                                   @Valid @RequestBody DormRoom room) {
        dormService.updateRoom(id, room);
        return Result.success("更新成功", null);
    }

    @GetMapping("/applications")
    @Operation(summary = "分页查询申请", description = "分页查询调宿/退宿申请列表")
    public Result<PageResult<DormApplication>> getApplications(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "类型（1-调宿，2-退宿）") @RequestParam(required = false) Integer type,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        // 非管理员只能查看自己的申请
        if (!SecurityUtils.hasRole("ADMIN", "DORM_ADMIN")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(dormService.getApplications(page, size, userId, type, status));
    }

    @GetMapping("/applications/{id}")
    @Operation(summary = "获取申请详情", description = "根据申请ID获取详细信息")
    public Result<DormApplication> getApplicationById(@Parameter(description = "申请ID") @PathVariable Long id) {
        return Result.success(dormService.getApplicationById(id));
    }

    @PostMapping("/applications")
    @Operation(summary = "提交申请", description = "提交调宿或退宿申请")
    public Result<Void> createApplication(@Valid @RequestBody DormApplicationDTO dto) {
        dormService.createApplication(dto);
        return Result.success("申请提交成功", null);
    }

    @PutMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    @Operation(summary = "审批申请", description = "审批调宿/退宿申请（管理员/宿管权限）")
    public Result<Void> approveApplication(
            @Parameter(description = "申请ID") @PathVariable Long id,
            @Parameter(description = "是否通过") @RequestParam boolean approved,
            @Parameter(description = "审批备注") @RequestParam(required = false) String remark) {
        dormService.approveApplication(id, approved, remark);
        return Result.success(approved ? "审批通过" : "审批拒绝", null);
    }

    @GetMapping("/my-info")
    @Operation(summary = "获取我的住宿信息", description = "获取当前登录用户的宿舍信息")
    public Result<DormRoom> getMyDormInfo() {
        return Result.success(dormService.getMyDormInfo());
    }

    @GetMapping("/statistics/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    @Operation(summary = "获取入住率统计", description = "获取宿舍入住率统计数据（管理员/宿管权限）")
    public Result<Map<String, Object>> getOccupancyStats() {
        return Result.success(dormService.getOccupancyStats());
    }
}
