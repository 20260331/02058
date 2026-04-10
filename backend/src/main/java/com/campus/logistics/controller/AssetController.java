package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.AssetBorrowDTO;
import com.campus.logistics.dto.AssetDTO;
import com.campus.logistics.entity.Asset;
import com.campus.logistics.entity.AssetBorrow;
import com.campus.logistics.entity.AssetCategory;
import com.campus.logistics.entity.AssetMaintenance;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.AssetService;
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
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@Tag(name = "资产管理", description = "资产、借用、维护等接口")
public class AssetController {

    private final AssetService assetService;

    @GetMapping
    @Operation(summary = "分页查询资产", description = "根据条件分页查询资产列表")
    public Result<PageResult<Asset>> getAssets(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Integer categoryId,
            @Parameter(description = "状态（0-报废，1-闲置，2-在用，3-借出，4-维修中）") @RequestParam(required = false) Integer status,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        return Result.success(assetService.getAssets(page, size, categoryId, status, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取资产详情", description = "根据资产ID获取详细信息")
    public Result<Asset> getAssetById(@Parameter(description = "资产ID") @PathVariable Long id) {
        return Result.success(assetService.getAssetById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "创建资产", description = "创建新资产记录（管理员/资产管理员权限）")
    public Result<Void> createAsset(@Valid @RequestBody AssetDTO dto) {
        assetService.createAsset(dto);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "更新资产", description = "更新指定资产信息（管理员/资产管理员权限）")
    public Result<Void> updateAsset(@Parameter(description = "资产ID") @PathVariable Long id,
                                    @Valid @RequestBody AssetDTO dto) {
        assetService.updateAsset(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "删除资产", description = "删除指定资产（管理员/资产管理员权限）")
    public Result<Void> deleteAsset(@Parameter(description = "资产ID") @PathVariable Long id) {
        assetService.deleteAsset(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/categories")
    @Operation(summary = "获取资产分类", description = "获取所有资产分类列表")
    public Result<List<AssetCategory>> getCategories() {
        return Result.success(assetService.getCategories());
    }

    @GetMapping("/borrows")
    @Operation(summary = "分页查询借用记录", description = "分页查询资产借用记录")
    public Result<PageResult<AssetBorrow>> getBorrows(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "资产ID") @RequestParam(required = false) Long assetId,
            @Parameter(description = "状态（0-借用中，1-已归还，2-逾期）") @RequestParam(required = false) Integer status,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        // 非管理员只能查看自己的借用记录
        if (!SecurityUtils.hasRole("ADMIN", "ASSET_ADMIN")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(assetService.getBorrows(page, size, userId, assetId, status, keyword));
    }

    @GetMapping("/borrows/{id}")
    @Operation(summary = "获取借用详情", description = "根据借用记录ID获取详细信息")
    public Result<AssetBorrow> getBorrowById(@Parameter(description = "借用记录ID") @PathVariable Long id) {
        return Result.success(assetService.getBorrowById(id));
    }

    @PostMapping("/borrows")
    @Operation(summary = "申请借用", description = "提交资产借用申请")
    public Result<Void> createBorrow(@Valid @RequestBody AssetBorrowDTO dto) {
        assetService.createBorrow(dto);
        return Result.success("借用申请成功", null);
    }

    @PutMapping("/borrows/{id}/return")
    @Operation(summary = "归还资产", description = "归还借用的资产")
    public Result<Void> returnAsset(@Parameter(description = "借用记录ID") @PathVariable Long id) {
        assetService.returnAsset(id);
        return Result.success("归还成功", null);
    }

    @GetMapping("/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "分页查询维护记录", description = "分页查询资产维护记录（管理员/资产管理员权限）")
    public Result<PageResult<AssetMaintenance>> getMaintenances(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "资产ID") @RequestParam(required = false) Long assetId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(assetService.getMaintenances(page, size, assetId, status));
    }

    @PostMapping("/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "创建维护记录", description = "创建资产维护记录（管理员/资产管理员权限）")
    public Result<Void> createMaintenance(@Valid @RequestBody AssetMaintenance maintenance) {
        assetService.createMaintenance(maintenance);
        return Result.success("维护记录创建成功", null);
    }

    @PutMapping("/maintenances/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "完成维护", description = "标记资产维护完成（管理员/资产管理员权限）")
    public Result<Void> completeMaintenance(@Parameter(description = "维护记录ID") @PathVariable Long id) {
        assetService.completeMaintenance(id);
        return Result.success("维护完成", null);
    }

    @GetMapping("/statistics/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取状态分布", description = "获取资产状态分布统计（管理员/资产管理员权限）")
    public Result<List<Map<String, Object>>> getStatusDistribution() {
        return Result.success(assetService.getStatusDistribution());
    }

    @GetMapping("/statistics/category")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    @Operation(summary = "获取分类分布", description = "获取资产分类分布统计（管理员/资产管理员权限）")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        return Result.success(assetService.getCategoryDistribution());
    }
}
