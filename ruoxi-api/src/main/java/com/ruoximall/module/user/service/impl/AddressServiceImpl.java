package com.ruoximall.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.user.dto.AddressRequest;
import com.ruoximall.module.user.dto.AddressVO;
import com.ruoximall.module.user.entity.Address;
import com.ruoximall.module.user.mapper.AddressMapper;
import com.ruoximall.module.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    public List<AddressVO> list(Long userId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByAsc(Address::getCreatedAt))
                .stream().map(this::toVO).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddressVO add(Long userId, AddressRequest req) {
        Address addr = new Address();
        addr.setUserId(userId);
        addr.setReceiver(req.getReceiver());
        addr.setPhone(req.getPhone());
        addr.setProvince(req.getProvince());
        addr.setCity(req.getCity());
        addr.setDistrict(req.getDistrict());
        addr.setDetail(req.getDetail());
        addr.setIsDefault(req.getIsDefault() != null ? req.getIsDefault() : 0);
        addressMapper.insert(addr);

        // 设为默认时取消其他默认
        if (addr.getIsDefault() == 1) {
            clearOtherDefaults(userId, addr.getId());
        }

        return toVO(addr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, Long addressId, AddressRequest req) {
        Address addr = addressMapper.selectById(addressId);
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw new BusinessException(404, "地址不存在");
        }
        addr.setReceiver(req.getReceiver());
        addr.setPhone(req.getPhone());
        addr.setProvince(req.getProvince());
        addr.setCity(req.getCity());
        addr.setDistrict(req.getDistrict());
        addr.setDetail(req.getDetail());
        if (req.getIsDefault() != null) {
            addr.setIsDefault(req.getIsDefault());
            if (req.getIsDefault() == 1) {
                clearOtherDefaults(userId, addressId);
            }
        }
        addressMapper.updateById(addr);
    }

    @Override
    public void delete(Long userId, Long addressId) {
        Address addr = addressMapper.selectById(addressId);
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw new BusinessException(404, "地址不存在");
        }
        addressMapper.deleteById(addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long addressId) {
        Address addr = addressMapper.selectById(addressId);
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw new BusinessException(404, "地址不存在");
        }
        addr.setIsDefault(1);
        addressMapper.updateById(addr);
        clearOtherDefaults(userId, addressId);
    }

    private void clearOtherDefaults(Long userId, Long excludeId) {
        List<Address> others = addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .eq(Address::getIsDefault, 1)
                        .ne(Address::getId, excludeId));
        for (Address a : others) {
            a.setIsDefault(0);
            addressMapper.updateById(a);
        }
    }

    private AddressVO toVO(Address a) {
        return AddressVO.builder()
                .id(a.getId())
                .receiver(a.getReceiver())
                .phone(a.getPhone())
                .province(a.getProvince())
                .city(a.getCity())
                .district(a.getDistrict())
                .detail(a.getDetail())
                .isDefault(a.getIsDefault())
                .build();
    }
}
