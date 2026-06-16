package com.yyt.rehab.module.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.module.system.entity.SysDept;
import com.yyt.rehab.module.system.entity.SysUser;
import com.yyt.rehab.module.system.mapper.SysDeptMapper;
import com.yyt.rehab.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 通用参照数据(用户/科室名称解析), 供各模块装配展示字段。
 */
@Service
@RequiredArgsConstructor
public class RefDataService {

    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;

    public Map<Long, String> userNameMap() {
        return userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                        .select(SysUser::getId, SysUser::getRealName))
                .stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName, (a, b) -> a));
    }

    public Map<Long, String> deptNameMap() {
        return deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
                        .select(SysDept::getId, SysDept::getDeptName))
                .stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName, (a, b) -> a));
    }

    public String userName(Long id) {
        if (id == null) return null;
        SysUser u = userMapper.selectById(id);
        return u == null ? null : u.getRealName();
    }

    public List<SysUser> therapists() {
        return userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .in(SysUser::getUserType, List.of("THERAPIST", "THERAPIST_LEADER"))
                .eq(SysUser::getStatus, 1));
    }

    public <T, K> Map<K, T> index(List<T> list, Function<T, K> key) {
        return list.stream().collect(Collectors.toMap(key, Function.identity(), (a, b) -> a));
    }
}
