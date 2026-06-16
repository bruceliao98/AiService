package com.yyt.rehab.module.execution.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.execution.entity.TreatExecution;
import com.yyt.rehab.module.execution.service.ExecutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "治疗执行管理(5.x)")
@RestController
@RequestMapping("/execution")
@RequiredArgsConstructor
public class ExecutionController {

    private final ExecutionService executionService;

    @Operation(summary = "执行单个排程")
    @PostMapping("/execute")
    public ApiResult<Long> execute(@RequestBody Map<String, Object> body) {
        Long scheduleId = Long.valueOf(body.get("scheduleId").toString());
        String record = (String) body.get("treatRecord");
        Long therapistId = body.get("therapistId") == null ? null : Long.valueOf(body.get("therapistId").toString());
        Integer splitCount = body.get("splitCount") == null ? null : Integer.valueOf(body.get("splitCount").toString());
        String groupType = (String) body.get("groupType");
        String nextAction = (String) body.get("nextAction");
        Integer patientSign = body.get("patientSign") == null ? null : Integer.valueOf(body.get("patientSign").toString());
        return ApiResult.success(executionService.execute(scheduleId, record, therapistId, splitCount, groupType, nextAction, patientSign));
    }

    @Operation(summary = "批量执行")
    @PostMapping("/batch-execute")
    public ApiResult<Integer> batchExecute(@RequestBody List<Long> scheduleIds) {
        return ApiResult.success(executionService.batchExecute(scheduleIds));
    }

    @Operation(summary = "标记未做")
    @PostMapping("/undone")
    public ApiResult<Void> undone(@RequestBody Map<String, Object> body) {
        Long scheduleId = Long.valueOf(body.get("scheduleId").toString());
        executionService.markUndone(scheduleId, (String) body.get("remark"));
        return ApiResult.success();
    }

    @Operation(summary = "修改治疗记录")
    @PostMapping("/{id}/record")
    public ApiResult<Void> updateRecord(@PathVariable Long id, @RequestParam String treatRecord) {
        executionService.updateRecord(id, treatRecord);
        return ApiResult.success();
    }

    @Operation(summary = "执行记录分页")
    @GetMapping("/page")
    public ApiResult<PageResult<TreatExecution>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long therapistId,
            @RequestParam(required = false) String execStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Page<TreatExecution> page = executionService.page(current, size, patientId, therapistId, execStatus, date);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "患者执行记录")
    @GetMapping("/patient/{patientId}")
    public ApiResult<List<TreatExecution>> byPatient(@PathVariable Long patientId) {
        return ApiResult.success(executionService.listByPatient(patientId));
    }
}
