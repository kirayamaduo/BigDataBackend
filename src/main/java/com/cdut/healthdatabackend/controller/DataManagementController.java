package com.cdut.healthdatabackend.controller;

import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.dto.DataCleansingResultDto;
import com.cdut.healthdatabackend.dto.DataDeduplicationResultDto;
import com.cdut.healthdatabackend.service.PatientRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-management")
public class DataManagementController {

    @Autowired
    private PatientRecordService patientRecordService;

    /**
     * 执行数据清洗任务
     * 查找身高或体重数据不合规的记录
     */
    @PostMapping("/cleanse")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RESEARCHER')")
    public CommonResult<DataCleansingResultDto> cleanseData() {
        DataCleansingResultDto result = patientRecordService.cleansePatientRecords();
        return CommonResult.success(result);
    }

    /**
     * 【新增】执行数据去重任务
     * 根据 patient_identifier 字段查找重复记录，并保留最新的一条
     */
    @PostMapping("/deduplicate")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RESEARCHER')")
    public CommonResult<DataDeduplicationResultDto> deduplicateData() {
        DataDeduplicationResultDto result = patientRecordService.deduplicatePatientRecords();
        return CommonResult.success(result);
    }
}