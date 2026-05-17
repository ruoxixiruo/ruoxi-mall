package com.ruoximall.module.user.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.user.dto.LoginRequest;
import com.ruoximall.module.user.dto.RegisterRequest;
import com.ruoximall.module.user.dto.UserVO;
import com.ruoximall.module.user.service.UserService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.ruoximall.module.user.entity.User;
import com.ruoximall.module.user.mapper.UserMapper;
import java.util.Map;

@Tag(name = "用户模块", description = "注册、登录、个人信息")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest req) {
        UserVO user = userService.register(req);
        return Result.success(user);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        return Result.success(userService.login(req));
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> body) {
        Long userId = UserContext.getCurrentUserId();
        String newPassword = body.get("password");
        if (newPassword == null || newPassword.length() < 3) {
            throw new com.ruoximall.common.exception.BusinessException(400, "密码至少3位");
        }
        User user = userMapper.selectById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        return Result.success();
    }

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        Long userId = UserContext.getCurrentUserId();
        UserVO user = userService.getProfile(userId);
        return Result.success(user);
    }
}
