package com.yyt.rehab.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("treat_schedule")
public class TreatSchedule extends BaseEntity {
    private Long patientId;
    private Long therapistId;
    private Long roomId;
    private Long itemId;
    private Long orderId;
    private String orderType;
    private LocalDate scheduleDate;
    private String startTime;
    private String endTime;
    private Integer duration;
    private String simplePeriod;
    private String treatDesc;
    private String status;
    private Integer isManual;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private String patientNo;
    @TableField(exist = false)
    private String bedNo;
    @TableField(exist = false)
    private String therapistName;
    @TableField(exist = false)
    private String roomName;
    @TableField(exist = false)
    private String itemName;
}
