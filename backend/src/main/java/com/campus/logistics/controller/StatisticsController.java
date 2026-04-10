package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Tag(name = "统计分析", description = "仪表盘数据、趋势统计等接口（需管理员权限）")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取仪表盘数据", description = "获取首页仪表盘统计数据（管理员/资产管理员权限）")
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(statisticsService.getDashboardData());
    }

    @GetMapping("/repair-trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取报修趋势", description = "获取报修工单趋势统计数据（管理员/资产管理员权限）")
    public Result<List<Map<String, Object>>> getRepairTrend() {
        return Result.success(statisticsService.getRepairTrend());
    }

    @GetMapping("/satisfaction")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取满意度统计", description = "获取报修满意度统计数据（管理员/资产管理员权限）")
    public Result<Map<String, Object>> getSatisfactionStats() {
        return Result.success(statisticsService.getSatisfactionStats());
    }

    @GetMapping("/asset-usage")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取资产使用统计", description = "获取资产使用统计数据（管理员/资产管理员权限）")
    public Result<Map<String, Object>> getAssetUsageStats() {
        return Result.success(statisticsService.getAssetUsageStats());
    }

    @GetMapping("/dorm-occupancy")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取宿舍入住率", description = "获取宿舍入住率统计数据（管理员权限）")
    public Result<Map<String, Object>> getDormOccupancy() {
        return Result.success(statisticsService.getDormOccupancy());
    }
}
