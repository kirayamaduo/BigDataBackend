package com.cdut.healthdatabackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cdut.healthdatabackend.pojo.User;

public interface UserService extends IService<User> {
    // IService<T> 已经包含了大部分通用的业务逻辑方法
    // 未来可以在这里添加特有的业务方法，例如：
    // User findByUsername(String username);
}