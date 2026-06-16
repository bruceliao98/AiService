package com.yyt.rehab.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static LoginUser getLoginUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            return (LoginUser) auth.getPrincipal();
        }
        return null;
    }

    public static Long getUserId() {
        LoginUser u = getLoginUser();
        return u == null ? null : u.getUserId();
    }

    public static String getUsername() {
        LoginUser u = getLoginUser();
        return u == null ? null : u.getUsername();
    }
}
