package com.yyt.rehab.module.patient.dto;

import com.yyt.rehab.module.patient.entity.WardRound;
import lombok.Data;

import java.util.List;

@Data
public class WardRoundCreateRequest {
    private WardRound round;
    private List<Long> patientIds;
}
