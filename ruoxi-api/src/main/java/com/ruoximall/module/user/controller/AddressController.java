package com.ruoximall.module.user.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.user.dto.AddressRequest;
import com.ruoximall.module.user.dto.AddressVO;
import com.ruoximall.module.user.service.AddressService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "地址模块", description = "收货地址管理")
@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "地址列表")
    @GetMapping
    public Result<List<AddressVO>> list() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(addressService.list(userId));
    }

    @Operation(summary = "新增地址")
    @PostMapping
    public Result<AddressVO> add(@Valid @RequestBody AddressRequest req) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(addressService.add(userId, req));
    }

    @Operation(summary = "更新地址")
    @PutMapping("/{id}")
    public Result<?> update(@Parameter(description = "地址ID") @PathVariable Long id,
                            @Valid @RequestBody AddressRequest req) {
        Long userId = UserContext.getCurrentUserId();
        addressService.update(userId, id, req);
        return Result.success();
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<?> delete(@Parameter(description = "地址ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        addressService.delete(userId, id);
        return Result.success();
    }

    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    public Result<?> setDefault(@Parameter(description = "地址ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        addressService.setDefault(userId, id);
        return Result.success();
    }
}
