package com.yyt.rehab.module.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assess_record_detail")
public class AssessRecordDetail extends BaseEntity {
    private Long recordId;
    private Long scaleItemId;
    private String itemName;
    private BigDecimal score;
    private String optionLabel;
    private BigDecimal difficulty;
    private String remark;
}
