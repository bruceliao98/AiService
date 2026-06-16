package com.yyt.rehab.module.assessment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AssessSubmitRequest {
    private Long patientId;
    private Long scaleId;
    private String stage;
    private String conclusion;
    private List<DetailInput> details;

    @Data
    public static class DetailInput {
        private Long scaleItemId;
        private BigDecimal score;
        private String optionLabel;
    }
}
