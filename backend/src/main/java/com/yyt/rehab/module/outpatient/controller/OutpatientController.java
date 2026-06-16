package com.yyt.rehab.module.outpatient.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.outpatient.entity.RehabAppointment;
import com.yyt.rehab.module.outpatient.service.OutpatientService;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "门诊治疗管理(9.x)")
@RestController
@RequestMapping("/outpatient")
@RequiredArgsConstructor
public class OutpatientController {

    private final OutpatientService outpatientService;

    @Operation(summary = "预约分页")
    @GetMapping("/page")
    public ApiResult<PageResult<RehabAppointment>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String status) {
        Page<RehabAppointment> page = outpatientService.page(current, size, date, status);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "新建预约")
    @PostMapping
    public ApiResult<Long> create(@RequestBody RehabAppointment a) {
        return ApiResult.success(outpatientService.create(a));
    }

    @Operation(summary = "更新预约状态")
    @PostMapping("/{id}/status/{status}")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @PathVariable String status) {
        outpatientService.updateStatus(id, status);
        return ApiResult.success();
    }

    @Operation(summary = "删除预约")
    @DeleteMapping("/{id}")
    public ApiResult<Void> remove(@PathVariable Long id) {
        outpatientService.remove(id);
        return ApiResult.success();
    }

    @Operation(summary = "门诊患者列表")
    @GetMapping("/patients")
    public ApiResult<List<RehabPatient>> outpatients() {
        return ApiResult.success(outpatientService.outpatients());
    }
}
