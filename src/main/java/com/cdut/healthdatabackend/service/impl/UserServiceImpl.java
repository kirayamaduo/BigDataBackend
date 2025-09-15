package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.mapper.UserMapper;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    // ServiceImpl<M, T> 提供了 IService<T> 的通用实现
    // M 是 Mapper 类型，T 是 Entity 类型
}