package com.yyt.rehab.module.mobile;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.execution.service.ExecutionService;
import com.yyt.rehab.module.patient.service.PatientService;
import com.yyt.rehab.module.schedule.entity.TreatSchedule;
import com.yyt.rehab.module.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动终端 / 数字大屏 (12.x)。大屏数据为公开访问(无需登录)。
 */
@Tag(name = "数字大屏(12.1)")
@RestController
@RequestMapping("/screen")
@RequiredArgsConstructor
public class ScreenController {

    private final ScheduleService scheduleService;
    private final ExecutionService executionService;
    private final PatientService patientService;

    @Operation(summary = "大屏今日治疗安排")
    @GetMapping("/board")
    public ApiResult<Map<String, Object>> board() {
        LocalDate today = LocalDate.now();
        List<TreatSchedule> schedules = scheduleService.board(today, null, null, null);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("date", today.toString());
        m.put("inHospital", patientService.countByStatus("IN_HOSPITAL"));
        m.put("scheduleCount", schedules.size());
        m.put("executedCount", executionService.countToday());
        m.put("schedules", schedules);
        return ApiResult.success(m);
    }
}
