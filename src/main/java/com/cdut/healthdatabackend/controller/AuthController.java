package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.enums.GlobalErrorCodeConstants;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.util.JwtUtil;
import com.cdut.healthdatabackend.dto.EmailCodeDto;
import com.cdut.healthdatabackend.dto.LoginDto;
import com.cdut.healthdatabackend.dto.PasswordResetDto;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.RoleService;
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private RoleService roleService;

    // 使用 ConcurrentHashMap 保证线程安全
    private static final Map<String, String> tempVerificationCodes = new ConcurrentHashMap<>();
    private static final Map<String, LocalDateTime> tempCodeExpiryTimes = new ConcurrentHashMap<>();

    /**
     * 请求注册验证码
     */
    @PostMapping("/request-register-code")
    public CommonResult<String> requestRegisterCode(@RequestBody EmailCodeDto emailCodeDto) {
        String email = emailCodeDto.getEmail();
        if (userService.count(new QueryWrapper<User>().eq("email", email)) > 0) {
            return CommonResult.error(409, "该邮箱已被注册");
        }

        // 【修正】调用一次服务，并接收返回的验证码
        String code = userService.generateAndSendVerificationCode(email);

        // 【修正】将返回的真实验证码存入临时 Map
        tempVerificationCodes.put(email, code);
        tempCodeExpiryTimes.put(email, LocalDateTime.now().plusMinutes(5));

        return CommonResult.success("验证码已发送至您的邮箱，请注意查收。");
    }

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public CommonResult<User> register(@RequestBody RegisterDto registerDto) {
        // (验证逻辑不变，但现在可以正确工作了)
        String storedCode = tempVerificationCodes.get(registerDto.getEmail());
        LocalDateTime expiryTime = tempCodeExpiryTimes.get(registerDto.getEmail());

        if (storedCode == null || !storedCode.equals(registerDto.getVerificationCode())) {
            return CommonResult.error(400, "验证码错误");
        }
        if (expiryTime == null || LocalDateTime.now().isAfter(expiryTime)) {
            return CommonResult.error(400, "验证码已过期");
        }

        User user = userService.register(registerDto);

        tempVerificationCodes.remove(registerDto.getEmail());
        tempCodeExpiryTimes.remove(registerDto.getEmail());

        user.setPasswordHash(null);
        return CommonResult.success(user);
    }

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginDto loginDto) {
        // (此方法代码不变)
        User user = userService.getOne(new QueryWrapper<User>().eq("user_name", loginDto.getUserName()));
        if (user == null || user.getIsDeleted() == 1 || user.getStatus() != 1) {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
        if (loginDto.getPassword().equals(user.getPasswordHash())) {
            List<UserRole> userRoles = userRoleService.list(new QueryWrapper<UserRole>().eq("user_id", user.getUserId()));
            List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());
            List<String> roleCodes = roleIds.isEmpty() ? Collections.emptyList() :
                    roleService.listByIds(roleIds).stream().map(Role::getRoleCode).collect(Collectors.toList());
            String token = jwtUtil.generateToken(user, roleCodes);
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getUserId());
            result.put("userName", user.getUserName());
            result.put("roles", roleCodes);
            return CommonResult.success(result);
        } else {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
    }

    /**
     * 请求密码重置验证码
     */
    @PostMapping("/request-password-reset-code")
    public CommonResult<String> requestPasswordResetCode(@RequestBody EmailCodeDto emailCodeDto) {
        // (此方法代码不变)
        String email = emailCodeDto.getEmail();
        if (userService.count(new QueryWrapper<User>().eq("email", email)) == 0) {
            return CommonResult.error(404, "该邮箱未注册");
        }
        userService.generateAndSendVerificationCode(email);
        return CommonResult.success("密码重置验证码已发送，请检查您的邮箱。");
    }

    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public CommonResult<String> resetPassword(@RequestBody PasswordResetDto passwordResetDto) {
        // (此方法代码不变)
        try {
            userService.resetPassword(
                    passwordResetDto.getEmail(),
                    passwordResetDto.getVerificationCode(),
                    passwordResetDto.getNewPassword()
            );
            return CommonResult.success("密码重置成功，您现在可以使用新密码登录。");
        } catch (ServiceException e) {
            return CommonResult.error(e.getCode(), e.getMessage());
        }
    }
}