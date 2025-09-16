package com.cdut.healthdatabackend.controller;

import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.dto.CorrelationDto;
import com.cdut.healthdatabackend.dto.GroupedStatisticsDto;
import com.cdut.healthdatabackend.dto.StatisticsDto;
import com.cdut.healthdatabackend.dto.TrendAnalysisDto;
import com.cdut.healthdatabackend.service.PatientRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private PatientRecordService patientRecordService;

    /**
     * 获取患者记录的描述性统计信息
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<StatisticsDto> getPatientRecordStatistics() {
        StatisticsDto statistics = patientRecordService.getStatistics();
        return CommonResult.success(statistics);
    }

    /**
     * 按记录类型获取分组的描述性统计信息
     */
    @GetMapping("/grouped-by-type")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<List<GroupedStatisticsDto>> getGroupedStatistics() {
        List<GroupedStatisticsDto> groupedStatistics = patientRecordService.getGroupedStatistics();
        return CommonResult.success(groupedStatistics);
    }

    /**
     * 获取身高和体重的相关性分析结果
     */
    @GetMapping("/correlation")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<CorrelationDto> getCorrelation() {
        CorrelationDto correlation = patientRecordService.getCorrelationAnalysis();
        return CommonResult.success(correlation);
    }

    /**
     * 【新增】获取平均体重的月度趋势分析
     */
    @GetMapping("/trend/weight-by-month")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public CommonResult<TrendAnalysisDto> getWeightTrend() {
        TrendAnalysisDto trend = patientRecordService.getWeightTrendAnalysis();
        return CommonResult.success(trend);
    }
}