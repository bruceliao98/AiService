package com.yyt.rehab.module.patient.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ward_round")
public class WardRound extends BaseEntity {
    private String roundNo;
    private LocalDate roundDate;
    private Long deptId;
    private Long leaderId;
    private String title;
    private String status;
    private String remark;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String leaderName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Integer patientCount;
}
