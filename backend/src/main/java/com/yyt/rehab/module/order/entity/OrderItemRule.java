package com.yyt.rehab.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item_rule")
public class OrderItemRule extends BaseEntity {
    private String hisCode;
    private Long itemId;
    private Integer times;
}
