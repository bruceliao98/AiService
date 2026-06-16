package com.yyt.rehab.module.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assess_scale_item")
public class AssessScaleItem extends BaseEntity {
    private Long scaleId;
    private String itemCode;
    private String itemName;
    private Integer seq;
    private BigDecimal maxScore;
    private String optionsJson;
    private BigDecimal adlDifficulty;
}
