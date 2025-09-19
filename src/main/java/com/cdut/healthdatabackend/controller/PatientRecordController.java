package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.service.PatientRecordService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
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
    @PreAuthorize("hasRole('RESEARCHER')") // 【新增】只有RESEARCHER角色的用户才能访问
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
    public CommonResult<IPage<PatientRecord>> listRecordsByPage(
            PageParam pageParam,
            @RequestParam(required = false) String recordType,
            @RequestParam(required = false) Long batchId, // Add batchId parameter
            @RequestParam(required = false) String orderByColumn,
            @RequestParam(required = false) String sortOrder) {
        Page<PatientRecord> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        // 【新增】处理排序逻辑
        if (orderByColumn != null && !orderByColumn.isEmpty() && sortOrder != null && !sortOrder.isEmpty()) {
            // 防止SQL注入，做一个简单的白名单校验
            List<String> allowedSortColumns = Arrays.asList("create_time", "update_time", "record_id");
            if (allowedSortColumns.contains(orderByColumn)) {
                if ("asc".equalsIgnoreCase(sortOrder)) {
                    page.addOrder(OrderItem.asc(orderByColumn));
                } else if ("desc".equalsIgnoreCase(sortOrder)) {
                    page.addOrder(OrderItem.desc(orderByColumn));
                }
            }
        }
        IPage<PatientRecord> recordPage = patientRecordService.getRecordsWithTags(page, recordType, batchId);
        return CommonResult.success(recordPage);
    }

    /**
     * 【新增】通过上传Excel文件批量导入患者记录
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('RESEARCHER')") // 只有研究员可以导入数据
    public CommonResult<String> importRecords(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return CommonResult.error(400, "上传的文件不能为空");
        }
        int count = patientRecordService.importRecordsFromExcel(file);
        return CommonResult.success("文件上传成功，共导入 " + count + " 条记录。");
    }

    /**
     * 【新增】将患者记录导出为Excel文件
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')") // 只有管理员和分析师可以导出
    public void exportRecords(HttpServletResponse response, @RequestParam(required = false) Long batchId) throws IOException {
        patientRecordService.exportRecordsToExcel(response, batchId);
    }
}