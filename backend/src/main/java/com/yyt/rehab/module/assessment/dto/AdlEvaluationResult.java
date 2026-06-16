package com.yyt.rehab.module.assessment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 3.4 ADL 智能评估结果 */
@Data
public class AdlEvaluationResult {
    private BigDecimal totalScore;
    private BigDecimal abilityValue;       // 患者能力值
    private String level;                  // 能力分级
    private String suggestion;             // 阶梯式方案建议
    private List<ItemAnalysis> items;
    private List<String> ladderPlan;       // 阶梯训练序列(按难度递增)

    @Data
    public static class ItemAnalysis {
        private Long scaleItemId;
        private String itemName;
        private BigDecimal score;
        private BigDecimal maxScore;
        private BigDecimal difficulty;
        private double scoreRatio;
        private String status;             // MASTERED / TARGET / TOO_HARD
    }
}
