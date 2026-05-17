package com.ruoximall.module.user.service;

import com.ruoximall.module.user.dto.LoginRequest;
import com.ruoximall.module.user.dto.RegisterRequest;
import com.ruoximall.module.user.dto.UserVO;

public interface UserService {

    UserVO register(RegisterRequest req);

    java.util.Map<String, Object> login(LoginRequest req);

    UserVO getProfile(Long userId);
}
