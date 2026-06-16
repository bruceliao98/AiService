package com.yyt.rehab.module.consultation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.consultation.entity.RehabConsultation;
import com.yyt.rehab.module.consultation.service.ConsultationService;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "会诊治疗管理(10.x)")
@RestController
@RequestMapping("/consultation")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    @Operation(summary = "会诊分页")
    @GetMapping("/page")
    public ApiResult<PageResult<RehabConsultation>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Page<RehabConsultation> page = consultationService.page(current, size, status);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "新建会诊")
    @PostMapping
    public ApiResult<Long> create(@RequestBody RehabConsultation c) {
        return ApiResult.success(consultationService.create(c));
    }

    @Operation(summary = "分配治疗师")
    @PostMapping("/{id}/assign/{therapistId}")
    public ApiResult<Void> assign(@PathVariable Long id, @PathVariable Long therapistId) {
        consultationService.assign(id, therapistId);
        return ApiResult.success();
    }

    @Operation(summary = "批量分配")
    @PostMapping("/batch-assign/{therapistId}")
    public ApiResult<Integer> batchAssign(@PathVariable Long therapistId, @RequestBody List<Long> ids) {
        return ApiResult.success(consultationService.batchAssign(ids, therapistId));
    }

    @Operation(summary = "更新状态")
    @PostMapping("/{id}/status/{status}")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @PathVariable String status) {
        consultationService.updateStatus(id, status);
        return ApiResult.success();
    }

    @Operation(summary = "会诊来源患者")
    @GetMapping("/patients")
    public ApiResult<List<RehabPatient>> consultPatients() {
        return ApiResult.success(consultationService.consultPatients());
    }
}
