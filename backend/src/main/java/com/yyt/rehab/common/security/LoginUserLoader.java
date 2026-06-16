package com.yyt.rehab.common.security;

public interface LoginUserLoader {

    LoginUser loadByUserId(Long userId);
}
