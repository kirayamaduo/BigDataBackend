package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.enums.GlobalErrorCodeConstants;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.util.JwtUtil;
import com.cdut.healthdatabackend.dto.LoginDto;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.RoleService;
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private RoleService roleService;

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public CommonResult<User> register(@RequestBody RegisterDto registerDto) {
        // ... (此方法代码不变)
        if (registerDto.getUserName() == null || registerDto.getPassword() == null) {
            return CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "用户名和密码不能为空");
        }
        User user = userService.register(registerDto);
        user.setPasswordHash(null);
        return CommonResult.success(user);
    }

    /**
     * 【新增】请求登录验证码接口
     */
    @PostMapping("/request-login-code")
    public CommonResult<String> requestLoginCode(@RequestBody LoginDto loginDto) {
        // 为了方便，我们复用了LoginDto，只使用其中的username字段
        if (loginDto.getUserName() == null) {
            return CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "用户名不能为空");
        }
        // 在真实场景中，这里不会返回验证码
        String code = userService.generateAndSaveLoginCode(loginDto.getUserName());
        // 模拟返回，方便测试
        return CommonResult.success("验证码已生成（模拟）：" + code);
    }

    /**
     * 用户登录接口 (已更新)
     */
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginDto loginDto) {
        // 1. 根据用户名查找用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", loginDto.getUserName());
        User user = userService.getOne(queryWrapper);

        // 2. 检查用户是否存在且状态正常
        if (user == null || user.getIsDeleted() == 1 || user.getStatus() != 1) {
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }

        // 3. 【新增】校验验证码
        if (user.getVerificationCode() == null || !user.getVerificationCode().equals(loginDto.getVerificationCode())) {
            return CommonResult.error(400, "验证码错误");
        }
        if (user.getCodeExpiryTime() == null || LocalDateTime.now().isAfter(user.getCodeExpiryTime())) {
            return CommonResult.error(400, "验证码已过期");
        }

        // 4. 匹配密码
        if (passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            // 登录成功后，立即清除验证码，防止重复使用
            user.setVerificationCode(null);
            user.setCodeExpiryTime(null);
            userService.updateById(user);

            // 5. 查询用户的角色信息
            QueryWrapper<UserRole> userRoleQueryWrapper = new QueryWrapper<>();
            userRoleQueryWrapper.eq("user_id", user.getUserId());
            List<Long> roleIds = userRoleService.list(userRoleQueryWrapper).stream()
                    .map(UserRole::getRoleId)
                    .collect(Collectors.toList());

            List<String> roleCodes = Collections.emptyList();
            if (!roleIds.isEmpty()) {
                QueryWrapper<Role> roleQueryWrapper = new QueryWrapper<>();
                roleQueryWrapper.in("role_id", roleIds);
                roleCodes = roleService.list(roleQueryWrapper).stream()
                        .map(Role::getRoleCode)
                        .collect(Collectors.toList());
            }

            // 6. 生成JWT Token
            String token = jwtUtil.generateToken(user, roleCodes);

            // 7. 将Token和用户信息返回给前端
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getUserId());
            result.put("userName", user.getUserName());
            result.put("roles", roleCodes);

            return CommonResult.success(result);
        } else {
            // 密码错误
            return CommonResult.error(GlobalErrorCodeConstants.LOGIN_ERROR);
        }
    }
}