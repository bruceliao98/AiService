package com.yyt.rehab.module.patient.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ward_round_detail")
public class WardRoundDetail extends BaseEntity {
    private Long roundId;
    private Long patientId;
    private Integer seq;
    private String roundRecord;
    private Integer finished;
    private LocalDateTime finishTime;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String patientName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String patientNo;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String bedNo;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String diagnosis;
}
