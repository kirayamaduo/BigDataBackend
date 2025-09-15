package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.mapper.UserRoleMapper;
import com.cdut.healthdatabackend.service.UserRoleService;
import org.springframework.stereotype.Service;

@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {
}