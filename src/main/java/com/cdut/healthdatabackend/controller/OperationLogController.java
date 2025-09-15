package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.common.result.PageParam;
import com.cdut.healthdatabackend.pojo.OperationLog;
import com.cdut.healthdatabackend.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 根据ID查询日志
     */
    @GetMapping("/{id}")
    public CommonResult<OperationLog> getLogById(@PathVariable Long id) {
        OperationLog log = operationLogService.getById(id);
        return CommonResult.success(log);
    }

    /**
     * 分页查询日志列表
     */
    @GetMapping("/page")
    public CommonResult<List<OperationLog>> listLogsByPage(PageParam pageParam) {
        Page<OperationLog> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<OperationLog> logPage = operationLogService.page(page);
        return CommonResult.successPageData(logPage);
    }
}