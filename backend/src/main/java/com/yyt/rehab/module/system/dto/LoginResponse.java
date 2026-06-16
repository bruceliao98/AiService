package com.yyt.rehab.module.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String userType;
    private Long deptId;
    private String deptName;
    private List<String> roles;
}
