package com.yyt.rehab.module.fee.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fee_push_log")
public class FeePushLog extends BaseEntity {
    private Long feeRecordId;
    private Long patientId;
    private String pushType;
    private String pushStatus;
    private String failReason;
    private String hisResponse;
    private LocalDateTime pushTime;
}
