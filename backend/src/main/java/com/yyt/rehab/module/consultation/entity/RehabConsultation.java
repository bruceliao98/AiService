package com.yyt.rehab.module.consultation.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_consultation")
public class RehabConsultation extends BaseEntity {
    private Long patientId;
    private Long fromDeptId;
    private String fromDeptName;
    private Long toDeptId;
    private String applyReason;
    private LocalDateTime applyTime;
    private Long assignedTherapistId;
    private String status;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private String assignedTherapistName;
}
