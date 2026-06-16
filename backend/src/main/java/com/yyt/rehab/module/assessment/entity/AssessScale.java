package com.yyt.rehab.module.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assess_scale")
public class AssessScale extends BaseEntity {
    private String scaleCode;
    private String scaleName;
    private String category;
    private String scaleType;
    private BigDecimal totalScore;
    private Integer pinned;
    private String version;
    private Integer status;
}
