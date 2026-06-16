package com.yyt.rehab.module.system.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.common.api.ApiResult;
import com.yyt.rehab.module.system.entity.SysDept;
import com.yyt.rehab.module.system.entity.SysDict;
import com.yyt.rehab.module.system.entity.SysUser;
import com.yyt.rehab.module.system.mapper.SysDeptMapper;
import com.yyt.rehab.module.system.mapper.SysDictMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公共参照数据")
@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class SysCommonController {

    private final RefDataService refDataService;
    private final SysDeptMapper deptMapper;
    private final SysDictMapper dictMapper;

    @Operation(summary = "治疗师列表")
    @GetMapping("/therapists")
    public ApiResult<List<SysUser>> therapists() {
        List<SysUser> list = refDataService.therapists();
        list.forEach(u -> u.setPassword(null));
        return ApiResult.success(list);
    }

    @Operation(summary = "科室/治疗组列表")
    @GetMapping("/depts")
    public ApiResult<List<SysDept>> depts() {
        return ApiResult.success(deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
                .orderByAsc(SysDept::getSort)));
    }

    @Operation(summary = "字典项")
    @GetMapping("/dict/{type}")
    public ApiResult<List<SysDict>> dict(@PathVariable String type) {
        return ApiResult.success(dictMapper.selectList(Wrappers.<SysDict>lambdaQuery()
                .eq(SysDict::getDictType, type).eq(SysDict::getStatus, 1).orderByAsc(SysDict::getSort)));
    }
}
