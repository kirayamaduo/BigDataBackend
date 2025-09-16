package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.RegisterDto;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.mapper.UserMapper;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.RoleService;//注入之后。可以调用他们的方法操作roles和user_roles表
import com.cdut.healthdatabackend.service.UserRoleService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleService roleService; // 新增注入 RoleService

    @Autowired
    private UserRoleService userRoleService; // 新增注入 UserRoleService
    @Transactional // 添加事务注解，确保用户创建和角色分配是一个原子操作
    @Override
    public User register(RegisterDto registerDto) {
        // 1. 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", registerDto.getUserName());
        if (this.baseMapper.selectCount(queryWrapper) > 0) {
            // 如果希望返回具体的错误信息，可以抛出自定义异常
            throw new ServiceException(409, "用户名已存在"); // 409 Conflict
        }

        // 2. 创建新的用户实体
        User newUser = new User();
        newUser.setUserName(registerDto.getUserName());

        // 3. 对密码进行加密
        String hashedPassword = passwordEncoder.encode(registerDto.getPassword());
        newUser.setPasswordHash(hashedPassword);

        newUser.setEmail(registerDto.getEmail());
        newUser.setPhoneNumber(registerDto.getPhoneNumber());

        // 设置默认值
        newUser.setStatus(1); // 1-正常
        newUser.setIsDeleted(0); // 0-未删除

        // 4. 将新用户插入数据库,
        this.baseMapper.insert(newUser);//它生成一条 INSERT SQL语句，并将 newUser 对象中的数据（用户名、密码等）插入到数据库的 users 表中

        // 5. 【新增】为新用户分配默认角色
        // 5.1 查询“分析师”角色的信息
        QueryWrapper<Role> roleQueryWrapper = new QueryWrapper<>();
        roleQueryWrapper.eq("role_code", "ANALYST"); // 使用角色代码查询，更可靠
        Role defaultRole = roleService.getOne(roleQueryWrapper);

        if (defaultRole != null) {
            // 5.2 创建用户-角色关联记录
            UserRole userRole = new UserRole();
            userRole.setUserId(newUser.getUserId()); // 设置新用户的ID
            userRole.setRoleId(defaultRole.getRoleId()); // 设置“分析师”角色的ID

            // 5.3 插入关联记录
            userRoleService.save(userRole);
        } else {
            // 如果默认角色不存在，可以抛出异常或记录日志
            // 这里我们抛出异常，让事务回滚，保证数据一致性
            throw new ServiceException(500, "系统错误：默认角色'ANALYST'未找到");
        }
        return newUser;
    }
}