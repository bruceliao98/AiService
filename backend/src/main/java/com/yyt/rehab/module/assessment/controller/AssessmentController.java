package com.yyt.rehab.module.assessment.controller;

import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.assessment.dto.AdlEvaluationResult;
import com.yyt.rehab.module.assessment.dto.AssessSubmitRequest;
import com.yyt.rehab.module.assessment.entity.AssessRecord;
import com.yyt.rehab.module.assessment.entity.AssessScale;
import com.yyt.rehab.module.assessment.entity.AssessScaleItem;
import com.yyt.rehab.module.assessment.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "康复评定管理(3.4)")
@RestController
@RequestMapping("/assessment")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    @Operation(summary = "量表列表")
    @GetMapping("/scales")
    public ApiResult<List<AssessScale>> scales(@RequestParam(required = false) String category,
                                               @RequestParam(required = false) String keyword) {
        return ApiResult.success(assessmentService.scales(category, keyword));
    }

    @Operation(summary = "量表条目")
    @GetMapping("/scale/{id}/items")
    public ApiResult<List<AssessScaleItem>> items(@PathVariable Long id) {
        return ApiResult.success(assessmentService.scaleItems(id));
    }

    @Operation(summary = "ADL智能评估(预览, 不保存)")
    @PostMapping("/adl-evaluate/{scaleId}")
    public ApiResult<AdlEvaluationResult> adlEvaluate(@PathVariable Long scaleId,
                                                      @RequestBody List<AssessSubmitRequest.DetailInput> details) {
        return ApiResult.success(assessmentService.evaluateAdl(scaleId, details));
    }

    @Operation(summary = "提交评估")
    @PostMapping("/submit")
    public ApiResult<Long> submit(@RequestBody AssessSubmitRequest req) {
        return ApiResult.success(assessmentService.submit(req));
    }

    @Operation(summary = "评估记录")
    @GetMapping("/records")
    public ApiResult<List<AssessRecord>> records(@RequestParam(required = false) Long patientId,
                                                 @RequestParam(required = false) Long scaleId) {
        return ApiResult.success(assessmentService.records(patientId, scaleId));
    }

    @Operation(summary = "评估详情")
    @GetMapping("/record/{id}")
    public ApiResult<AssessRecord> recordDetail(@PathVariable Long id) {
        return ApiResult.success(assessmentService.recordDetail(id));
    }

    @Operation(summary = "多疗程对比")
    @GetMapping("/compare")
    public ApiResult<List<AssessRecord>> compare(@RequestParam Long patientId, @RequestParam Long scaleId) {
        return ApiResult.success(assessmentService.compare(patientId, scaleId));
    }
}
