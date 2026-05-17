package com.ruoximall.module.user.converter;

import com.ruoximall.module.user.dto.UserVO;
import com.ruoximall.module.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserConverter {

    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    UserVO toVO(User user);
}
