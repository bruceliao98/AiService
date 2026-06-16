package com.yyt.rehab.module.fee.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fee_record")
public class FeeRecord extends BaseEntity {
    private Long patientId;
    private Long executionId;
    private Long itemId;
    private String itemName;
    private Integer times;
    private BigDecimal amount;
    private String feeType;
    private Integer refundCount;
    private String refundRemark;
    private String pushStatus;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private String failReason;
}
