package com.cdut.healthdatabackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.User;

public interface UserService extends IService<User> {
    /**
     * 用户注册方法
     */
    User register(RegisterDto registerDto);

    /**
     * 【新增】为指定用户生成并保存登录验证码
     * @param username 用户名
     * @return 返回生成的验证码，在真实场景中，这里应该触发邮件/短信发送
     */
    String generateAndSaveLoginCode(String username);
}