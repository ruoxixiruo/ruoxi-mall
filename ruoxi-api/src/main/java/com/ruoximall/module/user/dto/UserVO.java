package com.ruoximall.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户信息")
@Data
@Builder
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "状态: 1=正常, 0=禁用")
    private Integer status;

    @Schema(description = "角色: 0=用户, 1=管理员")
    private Integer role;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}
