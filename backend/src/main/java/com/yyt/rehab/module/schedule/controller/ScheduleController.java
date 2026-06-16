package com.yyt.rehab.module.schedule.controller;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.schedule.dto.ConflictInfo;
import com.yyt.rehab.module.schedule.entity.TreatRoom;
import com.yyt.rehab.module.schedule.entity.TreatSchedule;
import com.yyt.rehab.module.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "治疗排班管理(4.1)")
@RestController
@RequestMapping("/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "排程看板(按日期/治疗师/治疗室/患者)")
    @GetMapping("/board")
    public ApiResult<List<TreatSchedule>> board(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long therapistId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long patientId) {
        return ApiResult.success(scheduleService.board(date, therapistId, roomId, patientId));
    }

    @Operation(summary = "冲突检测")
    @PostMapping("/check-conflict")
    public ApiResult<List<ConflictInfo>> checkConflict(@RequestBody TreatSchedule s) {
        return ApiResult.success(scheduleService.checkConflict(s));
    }

    @Operation(summary = "新增排程")
    @PostMapping
    public ApiResult<Long> create(@RequestBody TreatSchedule s,
                                  @RequestParam(defaultValue = "false") boolean force) {
        return ApiResult.success(scheduleService.create(s, force));
    }

    @Operation(summary = "更新排程")
    @PutMapping
    public ApiResult<Void> update(@RequestBody TreatSchedule s) {
        scheduleService.update(s);
        return ApiResult.success();
    }

    @Operation(summary = "取消排程")
    @DeleteMapping("/{id}")
    public ApiResult<Void> cancel(@PathVariable Long id) {
        scheduleService.cancel(id);
        return ApiResult.success();
    }

    @Operation(summary = "指定日期自动延续(复制长嘱排程)")
    @PostMapping("/continue")
    public ApiResult<Integer> continueTo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long therapistId) {
        return ApiResult.success(scheduleService.continueTo(fromDate, toDate, therapistId));
    }

    @Operation(summary = "治疗室列表")
    @GetMapping("/rooms")
    public ApiResult<List<TreatRoom>> rooms() {
        return ApiResult.success(scheduleService.rooms());
    }
}
