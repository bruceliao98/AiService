package com.yyt.rehab.integration.his.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HisPatientDTO {
    private String hisPatientId;
    private String patientNo;
    private String name;
    private String gender;
    private Integer age;
    private Long deptId;
    private String bedNo;
    private String diagnosis;
    private String diseaseType;
    private String source;
    private LocalDateTime admitTime;
    private String status;
    private Long mainChargeId;
}
