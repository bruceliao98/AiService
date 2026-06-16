package com.yyt.rehab.module.execution.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("treat_execution")
public class TreatExecution extends BaseEntity {
    private Long scheduleId;
    private Long patientId;
    private Long therapistId;
    private Long itemId;
    private LocalDateTime executeTime;
    private String execStatus;
    private String treatRecord;
    private Integer splitCount;
    private String groupType;
    private String nextAction;
    private Integer patientSign;
    private String remark;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private String therapistName;
    @TableField(exist = false)
    private String itemName;
}
