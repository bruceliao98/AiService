package com.yyt.rehab.module.document.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.common.page.PageResult;
import com.yyt.rehab.module.document.entity.RehabDocument;
import com.yyt.rehab.module.document.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "康复电子文书(7.1)")
@RestController
@RequestMapping("/document")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @Operation(summary = "由治疗记录生成医保规范文书")
    @PostMapping("/generate")
    public ApiResult<Long> generate(@RequestParam Long patientId,
                                    @RequestParam(defaultValue = "MID") String stage) {
        return ApiResult.success(documentService.generate(patientId, stage));
    }

    @Operation(summary = "文书分页")
    @GetMapping("/page")
    public ApiResult<PageResult<RehabDocument>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String docType,
            @RequestParam(required = false) String status) {
        Page<RehabDocument> page = documentService.page(current, size, patientId, docType, status);
        return ApiResult.success(PageResult.of(page));
    }

    @Operation(summary = "文书详情(含渲染HTML)")
    @GetMapping("/{id}")
    public ApiResult<RehabDocument> detail(@PathVariable Long id) {
        return ApiResult.success(documentService.detail(id));
    }

    @Operation(summary = "审核签名")
    @PostMapping("/{id}/sign")
    public ApiResult<Void> sign(@PathVariable Long id) {
        documentService.sign(id);
        return ApiResult.success();
    }

    @Operation(summary = "归档")
    @PostMapping("/{id}/archive")
    public ApiResult<Void> archive(@PathVariable Long id) {
        documentService.archive(id);
        return ApiResult.success();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public ApiResult<Void> remove(@PathVariable Long id) {
        documentService.remove(id);
        return ApiResult.success();
    }
}
