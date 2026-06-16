package com.yyt.rehab.module.schedule.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConflictInfo {
    private String type;      // THERAPIST / PATIENT / ROOM
    private String message;
}
