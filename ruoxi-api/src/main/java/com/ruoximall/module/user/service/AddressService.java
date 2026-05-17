package com.ruoximall.module.user.service;

import com.ruoximall.module.user.dto.AddressRequest;
import com.ruoximall.module.user.dto.AddressVO;

import java.util.List;

public interface AddressService {

    List<AddressVO> list(Long userId);

    AddressVO add(Long userId, AddressRequest req);

    void update(Long userId, Long addressId, AddressRequest req);

    void delete(Long userId, Long addressId);

    void setDefault(Long userId, Long addressId);
}
