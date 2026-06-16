package com.yyt.rehab.module.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.common.security.JwtUtil;
import com.yyt.rehab.common.security.LoginUser;
import com.yyt.rehab.module.system.dto.LoginRequest;
import com.yyt.rehab.module.system.dto.LoginResponse;
import com.yyt.rehab.module.system.entity.SysDept;
import com.yyt.rehab.module.system.entity.SysUser;
import com.yyt.rehab.module.system.mapper.SysDeptMapper;
import com.yyt.rehab.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest req) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, req.getUsername()));
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已停用");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        LoginUser loginUser = buildLoginUser(user);
        String token = jwtUtil.generate(user.getId(), user.getUsername());

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(loginUser.getUserId());
        resp.setUsername(loginUser.getUsername());
        resp.setRealName(loginUser.getRealName());
        resp.setUserType(user.getUserType());
        resp.setDeptId(loginUser.getDeptId());
        resp.setDeptName(loginUser.getDeptName());
        resp.setRoles(loginUser.getRoles());
        return resp;
    }

    public LoginUser loadByUserId(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return buildLoginUser(user);
    }

    private LoginUser buildLoginUser(SysUser user) {
        LoginUser lu = new LoginUser();
        lu.setUserId(user.getId());
        lu.setUsername(user.getUsername());
        lu.setRealName(user.getRealName());
        lu.setDeptId(user.getDeptId());
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            lu.setDeptName(dept == null ? null : dept.getDeptName());
        }
        List<String> roles = userMapper.selectRoleCodes(user.getId());
        lu.setRoles(roles);
        return lu;
    }
}
