package com.yyt.rehab.module.insurance.controller;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.insurance.entity.InsuranceLimit;
import com.yyt.rehab.module.insurance.service.InsuranceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "医保风控管理(11.3)")
@RestController
@RequestMapping("/insurance")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService insuranceService;

    @Operation(summary = "医保限额列表")
    @GetMapping("/limits")
    public ApiResult<List<InsuranceLimit>> limits() {
        return ApiResult.success(insuranceService.limits());
    }

    @Operation(summary = "保存医保限额")
    @PostMapping("/limit")
    public ApiResult<Void> saveLimit(@RequestBody InsuranceLimit limit) {
        insuranceService.saveLimit(limit);
        return ApiResult.success();
    }

    @Operation(summary = "删除医保限额")
    @DeleteMapping("/limit/{id}")
    public ApiResult<Void> removeLimit(@PathVariable Long id) {
        insuranceService.removeLimit(id);
        return ApiResult.success();
    }

    @Operation(summary = "医保限额前置检测")
    @GetMapping("/pre-check")
    public ApiResult<Map<String, Object>> preCheck(@RequestParam Long patientId, @RequestParam Long itemId) {
        return ApiResult.success(insuranceService.preCheck(patientId, itemId));
    }

    @Operation(summary = "生成医保治疗记录单")
    @GetMapping("/record-sheet/{patientId}")
    public ApiResult<Map<String, Object>> recordSheet(@PathVariable Long patientId) {
        return ApiResult.success(insuranceService.recordSheet(patientId));
    }
}
