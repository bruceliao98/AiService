package com.yyt.rehab.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item_match")
public class OrderItemMatch extends BaseEntity {
    private Long orderId;
    private Long itemId;
    private Integer times;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String itemName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Integer isManual;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.math.BigDecimal price;
}
