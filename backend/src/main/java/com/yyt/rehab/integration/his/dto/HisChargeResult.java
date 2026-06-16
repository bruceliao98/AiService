package com.yyt.rehab.integration.his.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HisChargeResult {
    private boolean success;
    private String failReason;
    private String hisResponse;

    public static HisChargeResult ok(String resp) {
        return new HisChargeResult(true, null, resp);
    }

    public static HisChargeResult fail(String reason) {
        return new HisChargeResult(false, reason, null);
    }
}
