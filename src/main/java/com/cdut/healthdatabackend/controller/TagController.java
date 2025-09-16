package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.Tag;
import com.cdut.healthdatabackend.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tags")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RESEARCHER', 'ROLE_ANALYST')")
public class TagController {

    @Autowired
    private TagService tagService;

    @PostMapping
    public CommonResult<Boolean> createTag(@RequestBody Tag tag) {
        return CommonResult.success(tagService.save(tag));
    }

    @GetMapping
    public CommonResult<List<Tag>> getAllTags() {
        return CommonResult.success(tagService.list());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public CommonResult<Boolean> deleteTag(@PathVariable Long id) {
        return CommonResult.success(tagService.removeById(id));
    }
}