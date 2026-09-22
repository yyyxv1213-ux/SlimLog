package com.slimlog.modules.auth.controller;

import com.slimlog.common.Result;
import com.slimlog.modules.auth.AuthService;
import com.slimlog.modules.auth.dto.LoginRequest;
import com.slimlog.modules.auth.dto.RefreshRequest;
import com.slimlog.modules.auth.dto.RegisterRequest;
import com.slimlog.modules.auth.dto.TokenResponse;
import com.slimlog.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证接口：登录 / 注册 / 刷新令牌 / 注销 / 当前用户
 */
@Tag(name = "认证模块", description = "登录、注册、令牌刷新与注销")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<TokenResponse> login(@Validated @RequestBody LoginRequest request,
                                       HttpServletRequest httpRequest) {
        return Result.success(authService.login(request, getClientIp(httpRequest)));
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<TokenResponse> register(@Validated @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @Operation(summary = "刷新令牌")
    @PostMapping("/refresh")
    public Result<TokenResponse> refresh(@Validated @RequestBody RefreshRequest request) {
        return Result.success(authService.refresh(request));
    }

    @Operation(summary = "注销登录")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            authService.logout(header.substring(7));
        }
        return Result.success();
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<TokenResponse.UserInfo> me() {
        return Result.success(authService.currentUser(SecurityUtils.getUserId()));
    }

    private String getClientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }
}
