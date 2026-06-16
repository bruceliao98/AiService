package com.yyt.rehab.module.patient.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.patient.entity.PatientAssignment;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "康复患者管理")
@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @Operation(summary = "患者分页查询")
    @GetMapping("/page")
    public ApiResult<PageResult<RehabPatient>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) Long deptId) {
        Page<RehabPatient> page = patientService.page(current, size, keyword, status, source, deptId);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "患者详情")
    @GetMapping("/{id}")
    public ApiResult<RehabPatient> detail(@PathVariable Long id) {
        return ApiResult.success(patientService.detail(id));
    }

    @Operation(summary = "患者负责人列表")
    @GetMapping("/{id}/assignments")
    public ApiResult<List<PatientAssignment>> assignments(@PathVariable Long id) {
        return ApiResult.success(patientService.assignments(id));
    }

    @Operation(summary = "保存负责人")
    @PostMapping("/assignment")
    public ApiResult<Void> saveAssignment(@RequestBody PatientAssignment a) {
        patientService.saveAssignment(a);
        return ApiResult.success();
    }

    @Operation(summary = "删除负责人")
    @DeleteMapping("/assignment/{id}")
    public ApiResult<Void> removeAssignment(@PathVariable Long id) {
        patientService.removeAssignment(id);
        return ApiResult.success();
    }

    @Operation(summary = "调整主要负责人")
    @PostMapping("/{id}/main-charge/{therapistId}")
    public ApiResult<Void> changeMainCharge(@PathVariable Long id, @PathVariable Long therapistId) {
        patientService.changeMainCharge(id, therapistId);
        return ApiResult.success();
    }
}
