package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 新增用户
     */
    @PostMapping
    public CommonResult<Boolean> addUser(@RequestBody User user) {
        // 注意：此接口现在不处理密码加密，密码应由后端直接设置或通过特定服务处理
        // 如果需要管理员创建用户并设置密码，应调用userService中的加密方法
        boolean success = userService.save(user);
        return CommonResult.success(success);
    }

    /**
     * 根据ID删除用户 (逻辑删除)
     */
    @DeleteMapping("delete/{id}")
    public CommonResult<Boolean> deleteUser(@PathVariable Long id) {
        User user = new User();
        user.setUserId(id);
        user.setIsDeleted(1); // 标记为删除
        boolean success = userService.updateById(user);
        return CommonResult.success(success);
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public CommonResult<Boolean> updateUser(@RequestBody User user) {
        boolean success = userService.updateById(user);
        return CommonResult.success(success);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public CommonResult<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        return CommonResult.success(user);
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')") // 【新增】只有ADMIN角色的用户才能访问
    public CommonResult<List<User>> listUsersByPage(PageParam pageParam) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0); // 只查询未被删除的用户
        Page<User> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<User> userPage = userService.page(page, queryWrapper);
        return CommonResult.successPageData(userPage);
    }

}