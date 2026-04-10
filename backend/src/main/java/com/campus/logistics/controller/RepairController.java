package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.RepairFeedbackDTO;
import com.campus.logistics.dto.RepairOrderDTO;
import com.campus.logistics.entity.RepairOrder;
import com.campus.logistics.entity.RepairType;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.RepairService;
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
@RequestMapping("/api/repairs")
@RequiredArgsConstructor
@Tag(name = "报修服务", description = "报修工单管理、分配、评价等接口")
public class RepairController {

    private final RepairService repairService;

    @GetMapping
    @Operation(summary = "分页查询报修工单", description = "根据条件分页查询报修工单列表")
    public Result<PageResult<RepairOrder>> getOrders(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户ID（非管理员自动过滤）") @RequestParam(required = false) Long userId,
            @Parameter(description = "状态（0-待处理，1-处理中，2-已完成，3-已取消）") @RequestParam(required = false) Integer status,
            @Parameter(description = "报修类型ID") @RequestParam(required = false) Integer typeId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        // 非管理员和维修人员只能查看自己的工单
        if (!SecurityUtils.hasRole("ADMIN", "REPAIR")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(repairService.getOrders(page, size, userId, status, typeId, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取报修详情", description = "根据工单ID获取报修详细信息")
    public Result<RepairOrder> getOrderById(@Parameter(description = "工单ID") @PathVariable Long id) {
        return Result.success(repairService.getOrderById(id));
    }

    @PostMapping
    @Operation(summary = "提交报修", description = "提交新的报修工单")
    public Result<Void> createOrder(@Valid @RequestBody RepairOrderDTO dto) {
        repairService.createOrder(dto);
        return Result.success("报修提交成功", null);
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")
    @Operation(summary = "分配处理人", description = "为报修工单分配维修人员（管理员/维修人员权限）")
    public Result<Void> assignOrder(@Parameter(description = "工单ID") @PathVariable Long id,
                                    @Parameter(description = "处理人ID") @RequestParam Long handlerId) {
        repairService.assignOrder(id, handlerId);
        return Result.success("分配成功", null);
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")
    @Operation(summary = "完成报修", description = "标记报修工单为已完成（管理员/维修人员权限）")
    public Result<Void> completeOrder(@Parameter(description = "工单ID") @PathVariable Long id) {
        repairService.completeOrder(id);
        return Result.success("完成成功", null);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消报修", description = "取消指定的报修工单")
    public Result<Void> cancelOrder(@Parameter(description = "工单ID") @PathVariable Long id) {
        repairService.cancelOrder(id);
        return Result.success("取消成功", null);
    }

    @PostMapping("/{id}/feedback")
    @Operation(summary = "提交评价", description = "对完成的报修工单提交评价")
    public Result<Void> submitFeedback(@Parameter(description = "工单ID") @PathVariable Long id,
                                       @Valid @RequestBody RepairFeedbackDTO dto) {
        repairService.submitFeedback(id, dto);
        return Result.success("评价提交成功", null);
    }

    @GetMapping("/types")
    @Operation(summary = "获取报修类型", description = "获取所有报修类型列表")
    public Result<List<RepairType>> getTypes() {
        return Result.success(repairService.getTypes());
    }

    @GetMapping("/statistics/trend")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取报修趋势", description = "获取报修工单月度趋势统计（管理员权限）")
    public Result<List<Map<String, Object>>> getMonthlyTrend() {
        return Result.success(repairService.getMonthlyTrend());
    }

    @GetMapping("/statistics/type-distribution")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取类型分布", description = "获取报修类型分布统计（管理员权限）")
    public Result<List<Map<String, Object>>> getTypeDistribution() {
        return Result.success(repairService.getTypeDistribution());
    }

    @GetMapping("/statistics/rating")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取评分分布", description = "获取报修评价评分分布统计（管理员权限）")
    public Result<List<Map<String, Object>>> getRatingDistribution() {
        return Result.success(repairService.getRatingDistribution());
    }
}
