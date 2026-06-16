package com.yyt.rehab.module.system.controller;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.security.LoginUser;
import com.yyt.rehab.common.security.SecurityUtils;
import com.yyt.rehab.module.system.dto.LoginRequest;
import com.yyt.rehab.module.system.dto.LoginResponse;
import com.yyt.rehab.module.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResult.success(sysUserService.login(req));
    }

    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public ApiResult<LoginUser> me() {
        return ApiResult.success(SecurityUtils.getLoginUser());
    }

    @Operation(summary = "退出")
    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        return ApiResult.success();
    }
}
