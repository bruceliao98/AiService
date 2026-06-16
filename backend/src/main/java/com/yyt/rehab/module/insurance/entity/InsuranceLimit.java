package com.yyt.rehab.module.insurance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("insurance_limit")
public class InsuranceLimit extends BaseEntity {
    private String itemCode;
    private String itemName;
    private LocalDate insuranceDate;
    private BigDecimal limitAmount;
    private Integer limitTimes;
    private Integer isSelfPay;
}
