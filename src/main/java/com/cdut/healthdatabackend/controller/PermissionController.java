package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.Permission;
import com.cdut.healthdatabackend.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 新增权限
     */
    @PostMapping
    public CommonResult<Boolean> addPermission(@RequestBody Permission permission) {
        boolean success = permissionService.save(permission);
        return CommonResult.success(success);
    }

    /**
     * 根据ID删除权限
     */
    @DeleteMapping("/{id}")
    public CommonResult<Boolean> deletePermission(@PathVariable Long id) {
        boolean success = permissionService.removeById(id);
        return CommonResult.success(success);
    }

    /**
     * 更新权限信息
     */
    @PutMapping
    public CommonResult<Boolean> updatePermission(@RequestBody Permission permission) {
        boolean success = permissionService.updateById(permission);
        return CommonResult.success(success);
    }

    /**
     * 根据ID查询权限
     */
    @GetMapping("/{id}")
    public CommonResult<Permission> getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.getById(id);
        return CommonResult.success(permission);
    }

    /**
     * 分页查询权限列表
     */
    @GetMapping("/page")
    public CommonResult<List<Permission>> listPermissionsByPage(PageParam pageParam) {
        Page<Permission> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<Permission> permissionPage = permissionService.page(page);
        return CommonResult.successPageData(permissionPage);
    }
}