package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.UserRole;
import com.cdut.healthdatabackend.service.UserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-roles")
public class UserRoleController {

    @Autowired
    private UserRoleService userRoleService;

    /**
     * 为用户分配角色
     */
    @PostMapping
    public CommonResult<Boolean> assignRoleToUser(@RequestBody UserRole userRole) {
        boolean success = userRoleService.save(userRole);
        return CommonResult.success(success);
    }

    /**
     * 取消用户的某个角色
     */
    @DeleteMapping
    public CommonResult<Boolean> removeRoleFromUser(@RequestBody UserRole userRole) {
        QueryWrapper<UserRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userRole.getUserId());
        queryWrapper.eq("role_id", userRole.getRoleId());
        boolean success = userRoleService.remove(queryWrapper);
        return CommonResult.success(success);
    }

    /**
     * 查询某个用户的所有角色ID
     */
    @GetMapping("/user/{userId}")
    public CommonResult<List<UserRole>> getRolesByUserId(@PathVariable Long userId) {
        QueryWrapper<UserRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<UserRole> userRoles = userRoleService.list(queryWrapper);
        return CommonResult.success(userRoles);
    }
}