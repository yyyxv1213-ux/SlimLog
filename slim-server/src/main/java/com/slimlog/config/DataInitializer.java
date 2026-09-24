package com.slimlog.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.slimlog.entity.SysRole;
import com.slimlog.entity.SysUser;
import com.slimlog.entity.SysUserRole;
import com.slimlog.mapper.SysRoleMapper;
import com.slimlog.mapper.SysUserMapper;
import com.slimlog.mapper.SysUserRoleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动初始化：确保内置管理员账号存在（密码 admin123）。
 * 放这里而不是 SQL 里，因为密码需要 BCrypt 加密。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper userMapper, SysRoleMapper roleMapper,
                           SysUserRoleMapper userRoleMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        SysUser admin = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
        if (admin == null) {
            admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@slimlog.local");
            admin.setNickname("管理员");
            admin.setStatus(1);
            userMapper.insert(admin);

            SysRole adminRole = roleMapper.selectOne(
                    new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, "ADMIN"));
            if (adminRole != null) {
                SysUserRole rel = new SysUserRole();
                rel.setUserId(admin.getId());
                rel.setRoleId(adminRole.getId());
                userRoleMapper.insert(rel);
            }
            log.info("内置管理员账号已创建: admin / admin123");
        }
    }
}
