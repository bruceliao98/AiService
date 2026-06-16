package com.yyt.rehab.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("his_order")
public class HisOrder extends BaseEntity {
    private String hisOrderId;
    private Long patientId;
    private String orderType;
    private String orderName;
    private String hisCode;
    private String dosage;
    private String freq;
    private Integer totalTimes;
    private Integer usedTimes;
    private String doctorName;
    private LocalDateTime orderTime;
    private String source;
    private String orderClass;
    private String status;
    private Integer matched;
    private String remark;
    private LocalDateTime syncTime;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String patientName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String patientNo;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<com.yyt.rehab.module.order.entity.OrderItemMatch> matchedItems;
}
