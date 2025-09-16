package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.dto.LogQueryDto;
import com.cdut.healthdatabackend.pojo.OperationLog;
import com.cdut.healthdatabackend.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@PreAuthorize("hasAnyAuthority('ROLE_AUDITOR', 'ROLE_ADMIN')") // 只有审核员和管理员能访问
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
     * 【更新】分页并按条件查询日志列表
     * @param queryDto 查询条件 DTO
     * @return 分页的日志数据
     */
    @PostMapping("/search")
    public CommonResult<List<OperationLog>> searchLogs(@RequestBody LogQueryDto queryDto) {
        QueryWrapper<OperationLog> queryWrapper = new QueryWrapper<>();

        // 1. 构建查询条件
        // 按用户名模糊查询
        if (StringUtils.isNotBlank(queryDto.getUserName())) {
            queryWrapper.like("user_name", queryDto.getUserName());
        }
        // 按操作类型精确查询
        if (StringUtils.isNotBlank(queryDto.getOperationType())) {
            queryWrapper.eq("operation_type", queryDto.getOperationType());
        }
        // 按时间范围查询
        if (queryDto.getStartTime() != null) {
            queryWrapper.ge("operation_time", queryDto.getStartTime());
        }
        if (queryDto.getEndTime() != null) {
            queryWrapper.le("operation_time", queryDto.getEndTime());
        }

        // 2. 按操作时间降序排序
        queryWrapper.orderByDesc("operation_time");

        // 3. 执行分页查询
        Page<OperationLog> page = new Page<>(queryDto.getPageNo(), queryDto.getPageSize());
        Page<OperationLog> logPage = operationLogService.page(page, queryWrapper);

        return CommonResult.successPageData(logPage);
    }
}