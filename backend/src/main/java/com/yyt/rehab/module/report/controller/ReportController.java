package com.yyt.rehab.module.report.controller;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "康复数据报表(8.4)")
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "治疗师工作量(区分手工/非手工)")
    @GetMapping("/workload")
    public ApiResult<List<Map<String, Object>>> workload(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ApiResult.success(reportService.workload(start, end));
    }

    @Operation(summary = "治疗项目分布")
    @GetMapping("/item-stat")
    public ApiResult<List<Map<String, Object>>> itemStat(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ApiResult.success(reportService.itemStat(start, end));
    }

    @Operation(summary = "执行趋势")
    @GetMapping("/trend")
    public ApiResult<Map<String, Object>> trend(@RequestParam(defaultValue = "7") int days) {
        return ApiResult.success(reportService.trend(days));
    }
}
