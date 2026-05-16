
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.LoginRequest;
import com.example.schedule.dto.response.CurrentUserResponse;
import com.example.schedule.dto.response.LoginResponse;
import com.example.schedule.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证与权限", description = "登录、注销、用户信息")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "登录", description = "用户登录，返回访问令牌")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "注销", description = "用户注销")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.success();
    }
    
    @GetMapping("/me")
    @Operation(summary = "当前用户信息", description = "获取当前登录用户信息与角色")
    public ApiResponse<CurrentUserResponse> getCurrentUser() {
        return ApiResponse.success(authService.getCurrentUser());
    }
}
