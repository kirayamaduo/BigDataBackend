package com.cdut.healthdatabackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.dto.RegisterDto;
public interface UserService extends IService<User> {
    /**
     * 用户注册方法
     * @param registerDto 注册信息
     * @return 创建的用户
     */
    User register(RegisterDto registerDto);
}