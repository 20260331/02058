package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.UserDTO;
import com.campus.logistics.entity.Role;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户CRUD、角色管理等接口（需管理员权限）")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "分页查询用户", description = "根据条件分页查询用户列表")
    public Result<PageResult<User>> getUsers(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键词（用户名/姓名/学号）") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色ID") @RequestParam(required = false) Integer roleId,
            @Parameter(description = "状态（0-禁用，1-启用）") @RequestParam(required = false) Integer status) {
        return Result.success(userService.getUsers(page, size, keyword, roleId, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    public Result<User> getUserById(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建用户", description = "创建新用户（管理员权限）")
    public Result<Void> createUser(@Valid @RequestBody UserDTO dto) {
        userService.createUser(dto);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新用户", description = "更新指定用户信息")
    public Result<Void> updateUser(@Parameter(description = "用户ID") @PathVariable Long id, @Valid @RequestBody UserDTO dto) {
        userService.updateUser(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除用户", description = "删除指定用户（逻辑删除）")
    public Result<Void> deleteUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新用户状态", description = "启用或禁用用户账号")
    public Result<Void> updateStatus(@Parameter(description = "用户ID") @PathVariable Long id,
                                     @Parameter(description = "状态（0-禁用，1-启用）") @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "重置密码", description = "重置指定用户的密码为默认密码123456")
    public Result<Void> resetPassword(@Parameter(description = "用户ID") @PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码重置成功，新密码为123456", null);
    }

    @GetMapping("/roles")
    @Operation(summary = "获取角色列表", description = "获取系统所有角色列表")
    public Result<List<Role>> getRoles() {
        return Result.success(userService.getRoles());
    }
}
