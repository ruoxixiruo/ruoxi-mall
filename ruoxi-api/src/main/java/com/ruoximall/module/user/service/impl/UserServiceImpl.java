package com.ruoximall.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.user.dto.LoginRequest;
import com.ruoximall.module.user.dto.RegisterRequest;
import com.ruoximall.module.user.dto.UserVO;
import com.ruoximall.module.user.entity.User;
import com.ruoximall.module.user.mapper.UserMapper;
import com.ruoximall.module.user.service.UserService;
import com.ruoximall.module.user.converter.UserConverter;
import com.ruoximall.security.JwtUtil;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${app.default-password}")
    private String defaultPassword;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterRequest req) {
        // 1. 校验用户名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 2. 创建用户
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        user.setStatus(1);
        userMapper.insert(user);

        // 3. 返回 VO
        return toVO(user);
    }

    @Override
    public Map<String, Object> login(LoginRequest req) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        boolean needResetPassword = defaultPassword.equals(req.getPassword());

        return Map.of("token", token, "needResetPassword", needResetPassword);
    }

    @Override
    public UserVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return toVO(user);
    }

    private UserVO toVO(User user) {
        return UserConverter.INSTANCE.toVO(user);
    }
}
