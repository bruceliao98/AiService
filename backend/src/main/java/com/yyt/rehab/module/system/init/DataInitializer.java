package com.yyt.rehab.module.system.init;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.module.system.entity.SysUser;
import com.yyt.rehab.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时将明文密码(种子数据)加密为 BCrypt, 保证演示账号可登录。
 */
@Slf4j
@Order(1)
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        List<SysUser> users = userMapper.selectList(Wrappers.emptyWrapper());
        int fixed = 0;
        for (SysUser u : users) {
            String pwd = u.getPassword();
            if (pwd != null && !pwd.startsWith("$2")) {
                SysUser update = new SysUser();
                update.setId(u.getId());
                update.setPassword(passwordEncoder.encode(pwd));
                userMapper.updateById(update);
                fixed++;
            }
        }
        if (fixed > 0) {
            log.info("DataInitializer: 已加密 {} 个账号的初始明文密码", fixed);
        }
    }
}
