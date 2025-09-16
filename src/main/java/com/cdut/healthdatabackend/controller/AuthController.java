package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.enums.GlobalErrorCodeConstants;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.dto.LoginDto;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
//创建这个类专门负责认证相关的请求
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public CommonResult<User> register(@RequestBody RegisterDto registerDto) {
        // 参数校验（可以在这里添加，例如检查密码复杂度）
        if (registerDto.getUserName() == null || registerDto.getPassword() == null) {
            return CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "用户名和密码不能为空");
        }
        User user = userService.register(registerDto);
        // 为了安全，不返回密码的hash值
        user.setPasswordHash(null);
        return CommonResult.success(user);
    }

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public CommonResult<String> login(@RequestBody LoginDto loginDto) {
        // 1. 根据用户名查找用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", loginDto.getUserName());
        User user = userService.getOne(queryWrapper);

        // 2. 检查用户是否存在
        if (user == null || user.getIsDeleted() == 1) {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }

        // 3. 匹配密码
        if (passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            // 密码正确
            // 在实际项目中，这里会生成一个Token (例如JWT) 并返回给前端
            return CommonResult.success("登录成功！");
        } else {
            // 密码错误
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
    }
}