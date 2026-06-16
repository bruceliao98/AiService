package com.yyt.rehab.module.patient.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.patient.dto.WardRoundCreateRequest;
import com.yyt.rehab.module.patient.entity.WardRound;
import com.yyt.rehab.module.patient.entity.WardRoundDetail;
import com.yyt.rehab.module.patient.service.WardRoundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "患者查房(1.7)")
@RestController
@RequestMapping("/ward-round")
@RequiredArgsConstructor
public class WardRoundController {

    private final WardRoundService wardRoundService;

    @Operation(summary = "查房分页")
    @GetMapping("/page")
    public ApiResult<PageResult<WardRound>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Page<WardRound> page = wardRoundService.page(current, size, status);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "新建查房")
    @PostMapping
    public ApiResult<Long> create(@RequestBody WardRoundCreateRequest req) {
        return ApiResult.success(wardRoundService.create(req.getRound(), req.getPatientIds()));
    }

    @Operation(summary = "查房详情")
    @GetMapping("/{id}")
    public ApiResult<WardRound> detail(@PathVariable Long id) {
        return ApiResult.success(wardRoundService.detail(id));
    }

    @Operation(summary = "查房明细(含患者基本信息)")
    @GetMapping("/{id}/details")
    public ApiResult<List<WardRoundDetail>> details(@PathVariable Long id) {
        return ApiResult.success(wardRoundService.details(id));
    }

    @Operation(summary = "追加查房患者")
    @PostMapping("/{id}/patient/{patientId}")
    public ApiResult<Void> addPatient(@PathVariable Long id, @PathVariable Long patientId) {
        wardRoundService.addPatient(id, patientId);
        return ApiResult.success();
    }

    @Operation(summary = "调整查房顺序")
    @PostMapping("/reorder")
    public ApiResult<Void> reorder(@RequestBody List<WardRoundDetail> details) {
        wardRoundService.reorder(details);
        return ApiResult.success();
    }

    @Operation(summary = "保存查房记录(留档)")
    @PostMapping("/record")
    public ApiResult<Void> saveRecord(@RequestBody Map<String, Object> body) {
        Long detailId = Long.valueOf(body.get("detailId").toString());
        String record = (String) body.getOrDefault("record", "");
        boolean finished = Boolean.parseBoolean(String.valueOf(body.getOrDefault("finished", false)));
        wardRoundService.saveRecord(detailId, record, finished);
        return ApiResult.success();
    }

    @Operation(summary = "移除查房患者")
    @DeleteMapping("/detail/{detailId}")
    public ApiResult<Void> removeDetail(@PathVariable Long detailId) {
        wardRoundService.removeDetail(detailId);
        return ApiResult.success();
    }

    @Operation(summary = "更新查房状态")
    @PostMapping("/{id}/status/{status}")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @PathVariable String status) {
        wardRoundService.updateStatus(id, status);
        return ApiResult.success();
    }
}
