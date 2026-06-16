package com.yyt.rehab.module.outpatient.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_appointment")
public class RehabAppointment extends BaseEntity {
    private Long patientId;
    private Long therapistId;
    private Long itemId;
    private LocalDate appointDate;
    private String appointTime;
    private String status;
    private String remark;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private String therapistName;
    @TableField(exist = false)
    private String itemName;
}
