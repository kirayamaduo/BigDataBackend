package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.enums.GlobalErrorCodeConstants;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.util.JwtUtil;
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

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil; // 新增注入 JwtUtil

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public CommonResult<User> register(@RequestBody RegisterDto registerDto) {
        if (registerDto.getUserName() == null || registerDto.getPassword() == null) {
            return CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "用户名和密码不能为空");
        }
        User user = userService.register(registerDto);
        user.setPasswordHash(null);
        return CommonResult.success(user);
    }

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginDto loginDto) {
        // 1. 根据用户名查找用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", loginDto.getUserName());
        User user = userService.getOne(queryWrapper);

        // 2. 检查用户是否存在
        if (user == null || user.getIsDeleted() == 1 || user.getStatus() != 1) {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }

        // 3. 匹配密码
        if (passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            // 4. 【修改】密码正确，生成JWT Token
            String token = jwtUtil.generateToken(user);

            // 5. 【修改】将Token和一些用户信息返回给前端
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getUserId());
            result.put("userName", user.getUserName());

            return CommonResult.success(result);
        } else {
            // 密码错误
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
    }
}