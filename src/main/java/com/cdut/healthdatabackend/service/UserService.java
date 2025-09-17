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
     * 为指定邮箱生成并发送验证码
     * @param email 目标邮箱
     * @return 返回生成的验证码字符串 【<-- 修改返回类型】
     */
    String generateAndSendVerificationCode(String email); // 【<-- 修改返回类型】

    /**
     * 重置密码
     * @param email 邮箱
     * @param code 验证码
     * @param newPassword 新密码
     */
    void resetPassword(String email, String code, String newPassword);
}