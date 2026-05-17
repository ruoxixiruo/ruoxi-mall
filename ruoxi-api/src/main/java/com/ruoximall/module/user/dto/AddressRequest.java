package com.ruoximall.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "地址请求")
public class AddressRequest {

    @NotBlank(message = "收件人不能为空")
    @Schema(description = "收件人姓名")
    private String receiver;

    @NotBlank(message = "电话不能为空")
    @Schema(description = "收件人电话")
    private String phone;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "详细地址")
    private String detail;

    @Schema(description = "是否默认: 1=是, 0=否")
    private Integer isDefault;
}
