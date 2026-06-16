package com.yyt.rehab.module.patient.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_patient")
public class RehabPatient extends BaseEntity {
    private String patientNo;
    private String name;
    private String gender;
    private Integer age;
    private java.time.LocalDate birthDate;
    private Long deptId;
    private String bedNo;
    private String diagnosis;
    private String diseaseType;
    private String source;
    private LocalDateTime admitTime;
    private LocalDateTime dischargeTime;
    private String status;
    private Long mainChargeId;
    private String hisPatientId;
    private LocalDateTime syncTime;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String chargeName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String deptName;
}
