package com.yyt.rehab.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
    private String username;
    private String password;
    private String realName;
    private String userType;
    private String title;
    private Long deptId;
    private String phone;
    private String avatar;
    private Integer status;
}
