package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.PatientRecordTag;
import com.cdut.healthdatabackend.service.PatientRecordTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/record-tags")
@PreAuthorize("hasAnyAuthority('ROLE_RESEARCHER', 'ROLE_ADMIN')")
public class PatientRecordTagController {

    @Autowired
    private PatientRecordTagService patientRecordTagService;

    @PostMapping
    public CommonResult<Boolean> addTagToRecord(@RequestBody PatientRecordTag recordTag) {
        return CommonResult.success(patientRecordTagService.save(recordTag));
    }

    @DeleteMapping
    public CommonResult<Boolean> removeTagFromRecord(@RequestBody PatientRecordTag recordTag) {
        QueryWrapper<PatientRecordTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("record_id", recordTag.getRecordId()).eq("tag_id", recordTag.getTagId());
        return CommonResult.success(patientRecordTagService.remove(queryWrapper));
    }

    @GetMapping("/record/{recordId}")
    @PreAuthorize("hasAnyAuthority('ROLE_RESEARCHER', 'ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<List<PatientRecordTag>> getTagsByRecordId(@PathVariable Long recordId) {
        QueryWrapper<PatientRecordTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("record_id", recordId);
        return CommonResult.success(patientRecordTagService.list(queryWrapper));
    }

    @GetMapping("/tag/{tagId}")
    @PreAuthorize("hasAnyAuthority('ROLE_RESEARCHER', 'ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<List<PatientRecordTag>> getRecordsByTagId(@PathVariable Long tagId) {
        QueryWrapper<PatientRecordTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_id", tagId);
        return CommonResult.success(patientRecordTagService.list(queryWrapper));
    }
}