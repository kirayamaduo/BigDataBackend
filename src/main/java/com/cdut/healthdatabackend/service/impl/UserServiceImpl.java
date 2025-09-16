package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.mapper.UserMapper;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User register(RegisterDto registerDto) {
        // 1. 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", registerDto.getUserName());
        if (this.baseMapper.selectCount(queryWrapper) > 0) {
            // 如果希望返回具体的错误信息，可以抛出自定义异常
            throw new ServiceException(409, "用户名已存在"); // 409 Conflict
        }

        // 2. 创建新的用户实体
        User newUser = new User();
        newUser.setUserName(registerDto.getUserName());

        // 3. 对密码进行加密
        String hashedPassword = passwordEncoder.encode(registerDto.getPassword());
        newUser.setPasswordHash(hashedPassword);

        newUser.setEmail(registerDto.getEmail());
        newUser.setPhoneNumber(registerDto.getPhoneNumber());

        // 设置默认值
        newUser.setStatus(1); // 1-正常
        newUser.setIsDeleted(0); // 0-未删除

        // 4. 将新用户插入数据库
        this.baseMapper.insert(newUser);

        return newUser;
    }
}