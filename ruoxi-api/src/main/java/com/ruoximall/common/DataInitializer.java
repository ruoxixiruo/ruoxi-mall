package com.ruoximall.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.module.user.entity.User;
import com.ruoximall.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initAdmin() {
        return args -> {
            Long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
            if (count == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setRole(1);
                admin.setStatus(1);
                userMapper.insert(admin);
                System.out.println("=== 默认管理员已创建: admin/123456 ===");
            }
        };
    }
}
