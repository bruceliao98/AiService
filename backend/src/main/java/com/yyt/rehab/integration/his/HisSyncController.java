package com.yyt.rehab.integration.his;

import com.yyt.rehab.common.api.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "HIS集成")
@RestController
@RequestMapping("/his")
@RequiredArgsConstructor
public class HisSyncController {

    private final HisSyncService hisSyncService;

    @Operation(summary = "手动触发HIS全量同步")
    @PostMapping("/sync")
    public ApiResult<Map<String, Integer>> sync() {
        return ApiResult.success(hisSyncService.syncAll());
    }
}
