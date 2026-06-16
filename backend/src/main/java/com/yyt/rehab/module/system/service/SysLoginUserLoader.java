package com.yyt.rehab.module.system.service;

import com.yyt.rehab.common.security.LoginUser;
import com.yyt.rehab.common.security.LoginUserLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SysLoginUserLoader implements LoginUserLoader {

    private final SysUserService sysUserService;

    @Override
    public LoginUser loadByUserId(Long userId) {
        return sysUserService.loadByUserId(userId);
    }
}
