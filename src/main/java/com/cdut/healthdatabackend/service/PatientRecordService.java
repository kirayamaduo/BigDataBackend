package com.cdut.healthdatabackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cdut.healthdatabackend.dto.DataCleansingResultDto;
import com.cdut.healthdatabackend.dto.DataDeduplicationResultDto;
import com.cdut.healthdatabackend.dto.GroupedStatisticsDto;
import com.cdut.healthdatabackend.dto.StatisticsDto;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface PatientRecordService extends IService<PatientRecord> {

    /**
     * 从Excel文件批量导入患者记录
     */
    int importRecordsFromExcel(MultipartFile file);

    /**
     * 导出患者记录到Excel文件
     */
    void exportRecordsToExcel(HttpServletResponse response) throws IOException;

    /**
     * 对患者记录进行描述性统计
     */
    StatisticsDto getStatistics();

    /**
     * 按记录类型分组，对患者记录进行描述性统计
     */
    List<GroupedStatisticsDto> getGroupedStatistics();

    /**
     * 对患者记录执行数据清洗并返回报告
     */
    DataCleansingResultDto cleansePatientRecords();

    /**
     * 【新增】对患者记录执行去重操作
     * @return 数据去重结果的 DTO
     */
    DataDeduplicationResultDto deduplicatePatientRecords();
}