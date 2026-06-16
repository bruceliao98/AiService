package com.yyt.rehab.module.dashboard;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.execution.service.ExecutionService;
import com.yyt.rehab.module.fee.service.FeeService;
import com.yyt.rehab.module.order.service.OrderService;
import com.yyt.rehab.module.patient.service.PatientService;
import com.yyt.rehab.module.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Tag(name = "工作台")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PatientService patientService;
    private final OrderService orderService;
    private final ScheduleService scheduleService;
    private final ExecutionService executionService;
    private final FeeService feeService;

    @Operation(summary = "工作台概览")
    @GetMapping("/overview")
    public ApiResult<Map<String, Object>> overview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("inHospital", patientService.countByStatus("IN_HOSPITAL"));
        m.put("todaySchedule", scheduleService.countByDate(LocalDate.now()));
        m.put("todayExecution", executionService.countToday());
        m.put("orderStat", orderService.stat());
        m.put("feeStat", feeService.stat());
        return ApiResult.success(m);
    }
}
