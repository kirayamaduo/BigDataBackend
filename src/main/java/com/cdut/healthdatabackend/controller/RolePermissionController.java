package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.RolePermission;
import com.cdut.healthdatabackend.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role-permissions")
public class RolePermissionController {

    @Autowired
    private RolePermissionService rolePermissionService;

    /**
     * 为角色分配权限
     */
    @PostMapping
    public CommonResult<Boolean> assignPermissionToRole(@RequestBody RolePermission rolePermission) {
        boolean success = rolePermissionService.save(rolePermission);
        return CommonResult.success(success);
    }

    /**
     * 取消角色的某个权限
     */
    @DeleteMapping
    public CommonResult<Boolean> removePermissionFromRole(@RequestBody RolePermission rolePermission) {
        QueryWrapper<RolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", rolePermission.getRoleId());
        queryWrapper.eq("permission_id", rolePermission.getPermissionId());
        boolean success = rolePermissionService.remove(queryWrapper);
        return CommonResult.success(success);
    }

    /**
     * 查询某个角色的所有权限ID
     */
    @GetMapping("/role/{roleId}")
    public CommonResult<List<RolePermission>> getPermissionsByRoleId(@PathVariable Long roleId) {
        QueryWrapper<RolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", roleId);
        List<RolePermission> rolePermissions = rolePermissionService.list(queryWrapper);
        return CommonResult.success(rolePermissions);
    }
}