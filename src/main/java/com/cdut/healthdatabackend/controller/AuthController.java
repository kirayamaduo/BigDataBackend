// healthDataBackend/src/main/java/com/cdut/healthdatabackend/controller/AuthController.java
package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.enums.GlobalErrorCodeConstants;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.util.JwtUtil;
import com.cdut.healthdatabackend.dto.*; // Import all DTOs
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.RoleService;
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

    private static final Map<String, String> tempVerificationCodes = new ConcurrentHashMap<>();
    private static final Map<String, LocalDateTime> tempCodeExpiryTimes = new ConcurrentHashMap<>();

    // (注册、登录、找回密码等接口保持不变)
    @PostMapping("/request-register-code")
    public CommonResult<String> requestRegisterCode(@RequestBody EmailCodeDto emailCodeDto) {
        String email = emailCodeDto.getEmail();
        if (userService.count(new QueryWrapper<User>().eq("email", email)) > 0) {
            return CommonResult.error(409, "该邮箱已被注册");
        }
        String code = userService.generateAndSendVerificationCode(email);
        tempVerificationCodes.put(email, code);
        tempCodeExpiryTimes.put(email, LocalDateTime.now().plusMinutes(5));
        return CommonResult.success("验证码已发送至您的邮箱，请注意查收。");
    }
    @PostMapping("/register")
    public CommonResult<User> register(@RequestBody RegisterDto registerDto) {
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
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginDto loginDto) {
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
            result.put("avatarUrl", user.getAvatarUrl()); // Add avatarUrl to login response
            return CommonResult.success(result);
        } else {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
    }
    @PostMapping("/request-password-reset-code")
    public CommonResult<String> requestPasswordResetCode(@RequestBody EmailCodeDto emailCodeDto) {
        String email = emailCodeDto.getEmail();
        if (userService.count(new QueryWrapper<User>().eq("email", email)) == 0) {
            return CommonResult.error(404, "该邮箱未注册");
        }
        userService.generateAndSendVerificationCode(email);
        return CommonResult.success("密码重置验证码已发送，请检查您的邮箱。");
    }
    @PostMapping("/reset-password")
    public CommonResult<String> resetPassword(@RequestBody PasswordResetDto passwordResetDto) {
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


    // --- 【新增】专为已登录用户修改密码的接口 ---

    /**
     * 请求修改密码的验证码 (已登录状态)
     */
    @PostMapping("/request-password-change-code")
    public CommonResult<String> requestPasswordChangeCode() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = Long.parseLong(authentication.getName());
        User user = userService.getById(currentUserId);

        if (user == null || user.getEmail() == null || user.getEmail().isEmpty()) {
            return CommonResult.error(400, "用户不存在或未绑定邮箱");
        }
        // 复用同一个服务，为当前用户的邮箱发送验证码
        userService.generateAndSendVerificationCode(user.getEmail());
        return CommonResult.success("验证码已发送至您的绑定邮箱，请查收。");
    }

    /**
     * 确认修改密码 (已登录状态)
     */
    @PostMapping("/change-password")
    public CommonResult<String> changePassword(@RequestBody PasswordChangeDto passwordChangeDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = Long.parseLong(authentication.getName());
        User user = userService.getById(currentUserId);

        // 使用 Service 层的方法来重置密码，它包含了验证码校验逻辑
        try {
            userService.resetPassword(user.getEmail(), passwordChangeDto.getVerificationCode(), passwordChangeDto.getNewPassword());
            return CommonResult.success("密码修改成功，下次请使用新密码登录。");
        } catch (ServiceException e) {
            return CommonResult.error(e.getCode(), e.getMessage());
        }
    }
}