// healthDataBackend/src/main/java/com/cdut/healthdatabackend/controller/UserController.java
package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.dto.UserUpdateDto; // Import the new DTO
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // --- 【新增】获取当前登录用户信息的接口 ---
    @GetMapping("/me")
    public CommonResult<User> getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = authentication.getName();
        User user = userService.getById(Long.parseLong(currentUserId));
        if (user != null) {
            user.setPasswordHash(null); // Never return password hash
        }
        return CommonResult.success(user);
    }

    // --- 【新增】更新当前登录用户信息的接口 ---
    @PutMapping("/me")
    public CommonResult<Boolean> updateCurrentUserInfo(@RequestBody UserUpdateDto userUpdateDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = Long.parseLong(authentication.getName());
        User user = userService.getById(currentUserId);

        // 更新邮箱和电话
        if (StringUtils.hasText(userUpdateDto.getEmail())) {
            user.setEmail(userUpdateDto.getEmail());
        }
        if (StringUtils.hasText(userUpdateDto.getPhoneNumber())) {
            user.setPhoneNumber(userUpdateDto.getPhoneNumber());
        }

        // 修改密码逻辑
        if (StringUtils.hasText(userUpdateDto.getOldPassword()) && StringUtils.hasText(userUpdateDto.getNewPassword())) {
            // 验证旧密码
            if (!Objects.equals(user.getPasswordHash(), userUpdateDto.getOldPassword())) {
                throw new ServiceException(400, "旧密码不正确");
            }
            // 更新为新密码
            user.setPasswordHash(userUpdateDto.getNewPassword());
        }

        boolean success = userService.updateById(user);
        return CommonResult.success(success);
    }


    // --- 原有后台管理接口保持不变 ---

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<Boolean> addUser(@RequestBody User user) {
        boolean success = userService.save(user);
        return CommonResult.success(success);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<Boolean> deleteUser(@PathVariable Long id) {
        User user = new User();
        user.setUserId(id);
        user.setIsDeleted(1);
        boolean success = userService.updateById(user);
        return CommonResult.success(success);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<Boolean> updateUser(@RequestBody User user) {
        // Prevent password from being updated through this admin endpoint
        user.setPasswordHash(null);
        boolean success = userService.updateById(user);
        return CommonResult.success(success);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPasswordHash(null);
        }
        return CommonResult.success(user);
    }

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<List<User>> listUsersByPage(PageParam pageParam,
    @RequestParam(required = false) String userName,
    @RequestParam(required = false) Integer status) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        if (StringUtils.hasText(userName)) {
            queryWrapper.like("user_name", userName);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        Page<User> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<User> userPage = userService.page(page, queryWrapper);
        userPage.getRecords().forEach(user -> user.setPasswordHash(null)); // Hide password
        return CommonResult.successPageData(userPage);
    }
}