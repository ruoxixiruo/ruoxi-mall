package com.ruoximall.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "收货地址")
public class AddressVO {

    @Schema(description = "地址ID")
    private Long id;

    @Schema(description = "收件人姓名")
    private String receiver;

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
