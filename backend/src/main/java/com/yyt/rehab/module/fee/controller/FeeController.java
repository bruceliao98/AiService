package com.yyt.rehab.module.fee.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.fee.entity.FeeRecord;
import com.yyt.rehab.module.fee.service.FeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "治疗费用管理(6.7)")
@RestController
@RequestMapping("/fee")
@RequiredArgsConstructor
public class FeeController {

    private final FeeService feeService;

    @Operation(summary = "费用分页")
    @GetMapping("/page")
    public ApiResult<PageResult<FeeRecord>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String feeType,
            @RequestParam(required = false) String pushStatus) {
        Page<FeeRecord> page = feeService.page(current, size, patientId, feeType, pushStatus);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "实时费用监控(成功/失败列表)")
    @GetMapping("/monitor")
    public ApiResult<Map<String, Object>> monitor(@RequestParam(required = false) Long patientId) {
        return ApiResult.success(feeService.monitor(patientId));
    }

    @Operation(summary = "重推失败/待推送费用")
    @PostMapping("/retry")
    public ApiResult<Integer> retry() {
        return ApiResult.success(feeService.retryFailed());
    }

    @Operation(summary = "退费")
    @PostMapping("/{id}/refund")
    public ApiResult<Void> refund(@PathVariable Long id, @RequestParam(required = false) String remark) {
        feeService.refund(id, remark);
        return ApiResult.success();
    }

    @Operation(summary = "今日对账")
    @GetMapping("/reconciliation")
    public ApiResult<Map<String, Object>> reconciliation() {
        return ApiResult.success(feeService.todayReconciliation());
    }

    @Operation(summary = "费用统计")
    @GetMapping("/stat")
    public ApiResult<Map<String, Long>> stat() {
        return ApiResult.success(feeService.stat());
    }
}
