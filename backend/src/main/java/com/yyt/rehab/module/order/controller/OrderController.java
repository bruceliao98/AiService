package com.yyt.rehab.module.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.order.entity.HisOrder;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "康复医嘱管理")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "医嘱分页")
    @GetMapping("/page")
    public ApiResult<PageResult<HisOrder>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String orderClass,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer matched,
            @RequestParam(required = false) String keyword) {
        Page<HisOrder> page = orderService.page(current, size, patientId, orderType, orderClass, status, matched, keyword);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "匹配单条医嘱为治疗项目")
    @PostMapping("/{id}/match")
    public ApiResult<Integer> match(@PathVariable Long id) {
        return ApiResult.success(orderService.match(id));
    }

    @Operation(summary = "批量匹配患者未匹配医嘱")
    @PostMapping("/match-all")
    public ApiResult<Integer> matchAll(@RequestParam(required = false) Long patientId) {
        return ApiResult.success(orderService.matchAll(patientId));
    }

    @Operation(summary = "患者可排程医嘱(长嘱/临嘱汇总, 2.5)")
    @GetMapping("/patient/{patientId}/schedulable")
    public ApiResult<Map<String, List<HisOrder>>> schedulable(@PathVariable Long patientId) {
        return ApiResult.success(orderService.patientSchedulable(patientId));
    }

    @Operation(summary = "未匹配医嘱提醒清单")
    @GetMapping("/unmatched")
    public ApiResult<List<HisOrder>> unmatched() {
        return ApiResult.success(orderService.unmatched());
    }

    @Operation(summary = "治疗项目字典")
    @GetMapping("/items")
    public ApiResult<List<TreatItem>> items() {
        return ApiResult.success(orderService.items());
    }

    @Operation(summary = "医嘱统计")
    @GetMapping("/stat")
    public ApiResult<Map<String, Object>> stat() {
        return ApiResult.success(orderService.stat());
    }
}
