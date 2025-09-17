package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.mapper.UserMapper;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.EmailService;
import com.cdut.healthdatabackend.service.RoleService;
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private RoleService roleService;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private EmailService emailService;

    @Override
    @Transactional
    public User register(RegisterDto registerDto) {
        // 校验用户名和邮箱是否已存在（这部分逻辑在 Controller 层也做了，作为双重保障）
        if (this.baseMapper.selectCount(new QueryWrapper<User>().eq("user_name", registerDto.getUserName())) > 0) {
            throw new ServiceException(409, "用户名已存在");
        }
        if (registerDto.getEmail() != null && !registerDto.getEmail().isEmpty() && this.baseMapper.selectCount(new QueryWrapper<User>().eq("email", registerDto.getEmail())) > 0) {
            throw new ServiceException(409, "该邮箱已被注册");
        }

        // 创建新用户实例
        User newUser = new User();
        newUser.setUserName(registerDto.getUserName());
        newUser.setPasswordHash(registerDto.getPassword()); // 直接保存明文密码
        newUser.setEmail(registerDto.getEmail());
        newUser.setPhoneNumber(registerDto.getPhoneNumber());
        newUser.setStatus(1);
        newUser.setIsDeleted(0);
        this.baseMapper.insert(newUser);

        // 分配默认角色 "ANALYST"
        Role defaultRole = roleService.getOne(new QueryWrapper<Role>().eq("role_code", "ANALYST"));
        if (defaultRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(newUser.getUserId());
            userRole.setRoleId(defaultRole.getRoleId());
            userRoleService.save(userRole);
        } else {
            // 如果默认角色不存在，抛出异常以回滚事务
            throw new ServiceException(500, "系统错误：默认角色'ANALYST'未找到");
        }
        return newUser;
    }

    @Override
    public String generateAndSendVerificationCode(String email) {
        // 1. 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));

        // 2. 查找用户
        User user = this.getOne(new QueryWrapper<User>().eq("email", email));

        // 3. 根据场景处理验证码存储
        // 如果是“找回密码”场景（用户存在），则将验证码更新到数据库中该用户的记录上
        if (user != null) {
            user.setVerificationCode(code);
            user.setCodeExpiryTime(LocalDateTime.now().plusMinutes(5)); // 5分钟有效
            this.updateById(user);
        }
        // 如果是“注册”场景（用户不存在），则验证码不会存入数据库，
        // 而是由 Controller 层的临时Map来管理。

        // 4. 发送邮件
        String subject = "您的验证码";
        String text = "您好！\n\n您的验证码是：" + code + "\n\n该验证码5分钟内有效，请勿泄露给他人。\n\n智健数据 - 健康大数据平台";
        emailService.sendSimpleMail(email, subject, text);

        // 5. 在控制台打印验证码，方便开发阶段调试
        System.out.println("向 " + email + " 发送的验证码是：" + code);

        // 6. 返回生成的验证码，供 Controller 层使用
        return code;
    }

    @Override
    @Transactional
    public void resetPassword(String email, String code, String newPassword) {
        User user = this.getOne(new QueryWrapper<User>().eq("email", email));
        if (user == null) {
            throw new ServiceException(404, "该邮箱未注册");
        }

        // 验证码校验
        if (user.getVerificationCode() == null || !user.getVerificationCode().equals(code)) {
            throw new ServiceException(400, "验证码错误");
        }
        if (user.getCodeExpiryTime() == null || LocalDateTime.now().isAfter(user.getCodeExpiryTime())) {
            throw new ServiceException(400, "验证码已过期");
        }

        // 重置密码并清除验证码
        user.setPasswordHash(newPassword);
        user.setVerificationCode(null);
        user.setCodeExpiryTime(null);
        this.updateById(user);
    }
}