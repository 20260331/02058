package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.LoginResponse;
import com.campus.logistics.dto.PasswordRequest;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证模块", description = "用户认证相关接口")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录", description = "使用用户名和密码进行登录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @Operation(summary = "用户登出", description = "退出当前登录状态")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("登出成功", null);
    }

    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/info")
    public Result<User> getCurrentUserInfo() {
        return Result.success(authService.getCurrentUserInfo());
    }

    @Operation(summary = "修改密码", description = "修改当前用户的密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        authService.changePassword(request);
        return Result.success("密码修改成功", null);
    }
}
