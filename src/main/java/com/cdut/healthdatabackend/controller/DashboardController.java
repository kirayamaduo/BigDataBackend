package com.cdut.healthdatabackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.OperationLog;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.pojo.User;
import com.cdut.healthdatabackend.service.OperationLogService;
import com.cdut.healthdatabackend.service.PatientRecordService;
import com.cdut.healthdatabackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private PatientRecordService patientRecordService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/summary")
    public CommonResult<Map<String, Object>> getDashboardSummary() {
        Map<String, Object> result = new HashMap<>();

        // 1. 面板数据
        Map<String, Object> panelData = new HashMap<>();
        panelData.put("totalUsers", userService.count(new QueryWrapper<User>().eq("is_deleted", 0)));
        panelData.put("totalRecords", patientRecordService.count(new QueryWrapper<PatientRecord>().eq("is_deleted", 0)));
        panelData.put("todayNewRecords", patientRecordService.count(new QueryWrapper<PatientRecord>().ge("create_time", LocalDate.now())));
        panelData.put("pendingLogs", operationLogService.count(new QueryWrapper<OperationLog>().eq("operation_status", "PENDING")));
        result.put("panelData", panelData);

        // 2. 趋势图数据 (近7日)
        Map<String, Object> trendData = new HashMap<>();
        List<String> dates = IntStream.range(0, 7)
                .mapToObj(i -> LocalDate.now().minusDays(i))
                .map(date -> date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .sorted()
                .collect(Collectors.toList());

        Map<String, Long> dailyCounts = patientRecordService.list(new QueryWrapper<PatientRecord>().ge("create_time", LocalDate.now().minusDays(6)))
                .stream()
                .collect(Collectors.groupingBy(
                        record -> record.getCreateTime().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
                        Collectors.counting()
                ));

        List<Long> counts = dates.stream()
                .map(date -> dailyCounts.getOrDefault(date, 0L))
                .collect(Collectors.toList());

        trendData.put("dates", dates);
        trendData.put("counts", counts);
        result.put("trendData", trendData);

        // 3. 【新增】记录类型分布数据 (用于饼图)
        Map<String, Long> recordTypeDistribution = patientRecordService.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0))
                .stream()
                .collect(Collectors.groupingBy(PatientRecord::getRecordType, Collectors.counting()));

        result.put("recordTypeDistribution", recordTypeDistribution);


        return CommonResult.success(result);
    }
}