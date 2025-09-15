package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.mapper.RoleMapper;
import com.cdut.healthdatabackend.service.RoleService;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
}