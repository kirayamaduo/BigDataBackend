package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.mapper.UserMapper;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.RoleService;
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserRoleService userRoleService;

    @Override
    @Transactional
    public User register(RegisterDto registerDto) {
        // ... (此方法代码不变)
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", registerDto.getUserName());
        if (this.baseMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException(409, "用户名已存在");
        }

        User newUser = new User();
        newUser.setUserName(registerDto.getUserName());
        String hashedPassword = passwordEncoder.encode(registerDto.getPassword());
        newUser.setPasswordHash(hashedPassword);
        newUser.setEmail(registerDto.getEmail());
        newUser.setPhoneNumber(registerDto.getPhoneNumber());
        newUser.setStatus(1);
        newUser.setIsDeleted(0);
        this.baseMapper.insert(newUser);

        QueryWrapper<Role> roleQueryWrapper = new QueryWrapper<>();
        roleQueryWrapper.eq("role_code", "ANALYST");
        Role defaultRole = roleService.getOne(roleQueryWrapper);

        if (defaultRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(newUser.getUserId());
            userRole.setRoleId(defaultRole.getRoleId());
            userRoleService.save(userRole);
        } else {
            throw new ServiceException(500, "系统错误：默认角色'ANALYST'未找到");
        }
        return newUser;
    }

    @Override
    public String generateAndSaveLoginCode(String username) {
        // 1. 查找用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", username);
        User user = this.getOne(queryWrapper);

        if (user == null || user.getIsDeleted() == 1 || user.getStatus() != 1) {
            throw new ServiceException(404, "用户不存在或状态异常");
        }

        // 2. 生成一个6位数的随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));

        // 3. 设置验证码和5分钟的过期时间
        user.setVerificationCode(code);
        user.setCodeExpiryTime(LocalDateTime.now().plusMinutes(5));

        // 4. 更新数据库
        this.updateById(user);

        // 5. 返回验证码（用于模拟）
        // 在真实项目中，这里会调用邮件或短信服务发送 `code` 给用户，并且接口返回成功信息即可
        return code;
    }
}