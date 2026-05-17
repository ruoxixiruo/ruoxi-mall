package com.ruoximall.module.user.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoximall.common.PageResult;
import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.user.dto.UserVO;
import com.ruoximall.module.user.entity.User;
import com.ruoximall.module.user.mapper.UserMapper;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台", description = "用户管理（仅管理员）")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.default-password}")
    private String defaultPassword;

    @Operation(summary = "用户列表")
    @GetMapping
    public Result<PageResult<UserVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "搜索用户名") @RequestParam(required = false) String keyword) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(User::getUsername, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);

        var records = pageResult.getRecords().stream().map(u -> UserVO.builder()
                .id(u.getId()).username(u.getUsername())
                .email(u.getEmail()).phone(u.getPhone()).avatar(u.getAvatar())
                .status(u.getStatus()).role(u.getRole()).createdAt(u.getCreatedAt())
                .build()).toList();
        return Result.success(new PageResult<>(records, pageResult.getTotal(), page, size));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<UserVO> create(@Valid @RequestBody CreateUserRequest req) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");

        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (count > 0) throw new BusinessException(400, "用户名已存在");

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setRole(req.getRole() != null ? req.getRole() : 0);
        user.setStatus(1);
        userMapper.insert(user);

        return Result.success(UserVO.builder()
                .id(user.getId()).username(user.getUsername())
                .email(user.getEmail()).phone(user.getPhone())
                .role(user.getRole()).status(user.getStatus())
                .createdAt(user.getCreatedAt()).build());
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "1=启用, 0=禁用") @RequestParam Integer status) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");

        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success();
    }

    @Operation(summary = "重置密码（默认 123）")
    @PutMapping("/{id}/password")
    public Result<?> resetPassword(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");

        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setPassword(passwordEncoder.encode(defaultPassword));
        userMapper.updateById(user);
        return Result.success();
    }

    @Data
    public static class CreateUserRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
        private String email;
        private String phone;
        private Integer role;
    }
}
