package com.yyt.rehab.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("treat_item")
public class TreatItem extends BaseEntity {
    private String itemCode;
    private String itemName;
    private String category;
    private Integer isManual;
    private Integer stdMinutes;
    private BigDecimal price;
    private String hisCode;
    private Integer status;
}
