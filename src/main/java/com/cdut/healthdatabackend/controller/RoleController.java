package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.Role;
import com.cdut.healthdatabackend.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 新增角色
     */
    @PostMapping
    public CommonResult<Boolean> addRole(@RequestBody Role role) {
        boolean success = roleService.save(role);
        return CommonResult.success(success);
    }

    /**
     * 根据ID删除角色 (逻辑删除)
     */
    @DeleteMapping("/{id}")
    public CommonResult<Boolean> deleteRole(@PathVariable Long id) {
        Role role = new Role();
        role.setRoleId(id);
        role.setIsDeleted(1); // 标记为删除
        boolean success = roleService.updateById(role);
        return CommonResult.success(success);
    }

    /**
     * 更新角色信息
     */
    @PutMapping
    public CommonResult<Boolean> updateRole(@RequestBody Role role) {
        boolean success = roleService.updateById(role);
        return CommonResult.success(success);
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public CommonResult<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        return CommonResult.success(role);
    }

    /**
     * 分页查询角色列表
     */
    @GetMapping("/page")
    public CommonResult<List<Role>> listRolesByPage(PageParam pageParam) {
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0); // 只查询未被删除的角色
        Page<Role> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<Role> rolePage = roleService.page(page, queryWrapper);
        return CommonResult.successPageData(rolePage);
    }
}