package com.yyt.rehab.module.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assess_record")
public class AssessRecord extends BaseEntity {
    private Long patientId;
    private Long scaleId;
    private String scaleName;
    private String stage;
    private BigDecimal totalScore;
    private BigDecimal abilityValue;
    private String conclusion;
    private Long assessorId;
    private String assessorName;
    private LocalDateTime assessTime;
    private String status;

    @TableField(exist = false)
    private String patientName;
    @TableField(exist = false)
    private List<AssessRecordDetail> details;
}
