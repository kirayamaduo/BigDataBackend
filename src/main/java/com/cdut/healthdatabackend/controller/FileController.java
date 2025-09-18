// healthDataBackend/src/main/java/com/cdut/healthdatabackend/controller/FileController.java
package com.cdut.healthdatabackend.controller;

import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private UserService userService;

    // 定义头像上传的基础路径
    private final String UPLOAD_DIR = "static/avatars/";

    @PostMapping("/upload/avatar")
    public CommonResult<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. 获取当前登录用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = Long.parseLong(authentication.getName());

        // 2. 确保上传目录存在
        File uploadDir = new ClassPathResource(UPLOAD_DIR).getFile();
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 3. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

        // 4. 保存文件到服务器
        Path filePath = Paths.get(uploadDir.getAbsolutePath(), uniqueFilename);
        Files.copy(file.getInputStream(), filePath);

        // 5. 生成可访问的URL
        String avatarUrl = "/avatars/" + uniqueFilename;

        // 6. 更新用户信息
        User user = userService.getById(currentUserId);
        user.setAvatarUrl(avatarUrl);
        userService.updateById(user);

        return CommonResult.success(avatarUrl, "头像上传成功");
    }
}