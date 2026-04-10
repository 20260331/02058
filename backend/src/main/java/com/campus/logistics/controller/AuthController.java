package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.LoginResponse;
import com.campus.logistics.dto.PasswordRequest;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证接口", description = "用户认证、登出、密码管理等接口")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码进行登录验证，返回JWT令牌")
    public Result<LoginResponse> login(@Valid @RequestBody @Parameter(description = "登录请求，包含用户名和密码") LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户退出登录")
    public Result<Void> logout() {
        return Result.success("登出成功", null);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public Result<User> getCurrentUserInfo() {
        return Result.success(authService.getCurrentUserInfo());
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "当前登录用户修改自己的密码")
    public Result<Void> changePassword(@Valid @RequestBody @Parameter(description = "密码修改请求，包含旧密码和新密码") PasswordRequest request) {
        authService.changePassword(request);
        return Result.success("密码修改成功", null);
    }
}
