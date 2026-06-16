package com.yyt.rehab.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {
    private String dictType;
    private String dictCode;
    private String dictLabel;
    private Integer sort;
    private Integer status;
}
