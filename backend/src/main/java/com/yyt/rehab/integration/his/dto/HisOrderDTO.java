package com.yyt.rehab.integration.his.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HisOrderDTO {
    private String hisOrderId;
    private String hisPatientId;
    private String orderType;
    private String orderName;
    private String hisCode;
    private String dosage;
    private String freq;
    private Integer totalTimes;
    private Integer usedTimes;
    private String doctorName;
    private LocalDateTime orderTime;
    private String source;
    private String orderClass;
    private String status;
}
