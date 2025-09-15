package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.service.PatientRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class PatientRecordController {

    @Autowired
    private PatientRecordService patientRecordService;

    /**
     * 新增患者记录
     */
    @PostMapping
    public CommonResult<Boolean> addRecord(@RequestBody PatientRecord record) {
        boolean success = patientRecordService.save(record);
        return CommonResult.success(success);
    }

    /**
     * 根据ID删除记录 (逻辑删除)
     */
    @DeleteMapping("/{id}")
    public CommonResult<Boolean> deleteRecord(@PathVariable Long id) {
        PatientRecord record = new PatientRecord();
        record.setRecordId(id);
        record.setIsDeleted(1);
        boolean success = patientRecordService.updateById(record);
        return CommonResult.success(success);
    }

    /**
     * 更新记录信息
     */
    @PutMapping
    public CommonResult<Boolean> updateRecord(@RequestBody PatientRecord record) {
        boolean success = patientRecordService.updateById(record);
        return CommonResult.success(success);
    }

    /**
     * 根据ID查询记录
     */
    @GetMapping("/{id}")
    public CommonResult<PatientRecord> getRecordById(@PathVariable Long id) {
        PatientRecord record = patientRecordService.getById(id);
        return CommonResult.success(record);
    }

    /**
     * 分页查询记录列表
     */
    @GetMapping("/page")
    public CommonResult<List<PatientRecord>> listRecordsByPage(PageParam pageParam) {
        QueryWrapper<PatientRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        Page<PatientRecord> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<PatientRecord> recordPage = patientRecordService.page(page, queryWrapper);
        return CommonResult.successPageData(recordPage);
    }
}