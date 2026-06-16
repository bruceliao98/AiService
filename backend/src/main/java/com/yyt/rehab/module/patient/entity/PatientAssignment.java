package com.yyt.rehab.module.patient.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("patient_assignment")
public class PatientAssignment extends BaseEntity {
    private Long patientId;
    private Long therapistId;
    private String roleType;
    private String treatGroup;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String therapistName;
}
