package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.DataCleansingResultDto;
import com.cdut.healthdatabackend.dto.GroupedStatisticsDto;
import com.cdut.healthdatabackend.dto.StatisticsDto;
import com.cdut.healthdatabackend.mapper.PatientRecordMapper;
import com.cdut.healthdatabackend.pojo.OperationLog;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.service.OperationLogService;
import com.cdut.healthdatabackend.service.PatientRecordService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PatientRecordServiceImpl extends ServiceImpl<PatientRecordMapper, PatientRecord> implements PatientRecordService {

    @Autowired
    private OperationLogService operationLogService;

    @Override
    @Transactional
    public int importRecordsFromExcel(MultipartFile file) {
        // ... (此方法代码不变)
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long currentUserId = Long.parseLong(userDetails.getUsername());
        String currentUsername = "";

        List<PatientRecord> records = new ArrayList<>();
        String filename = file.getOriginalFilename();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            ObjectMapper objectMapper = new ObjectMapper();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                PatientRecord record = new PatientRecord();
                String patientIdentifier = row.getCell(0).getStringCellValue();
                String recordType = row.getCell(1).getStringCellValue();

                Map<String, Object> recordData = new LinkedHashMap<>();
                recordData.put("height_cm", row.getCell(2).getNumericCellValue());
                recordData.put("weight_kg", row.getCell(3).getNumericCellValue());
                recordData.put("blood_pressure", row.getCell(4).getStringCellValue());

                record.setPatientIdentifier(patientIdentifier);
                record.setRecordType(recordType);
                record.setRecordData(objectMapper.writeValueAsString(recordData));
                record.setCreatedByUserId(currentUserId);
                record.setCreateTime(LocalDateTime.now());
                record.setUpdateTime(LocalDateTime.now());
                record.setIsDeleted(0);

                records.add(record);
            }

            if (!records.isEmpty()) {
                this.saveBatch(records);
            }

            logOperation(currentUserId, currentUsername, "DATA_IMPORT",
                    "成功导入文件 '" + filename + "', 共 " + records.size() + " 条记录。", "SUCCESS");

            return records.size();

        } catch (Exception e) {
            logOperation(currentUserId, currentUsername, "DATA_IMPORT",
                    "导入文件 '" + filename + "' 失败: " + e.getMessage(), "FAILED");
            throw new ServiceException(500, "文件解析或数据导入失败: " + e.getMessage());
        }
    }

    @Override
    public void exportRecordsToExcel(HttpServletResponse response) throws IOException {
        // ... (此方法代码不变)
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long currentUserId = Long.parseLong(userDetails.getUsername());
        String currentUsername = "";

        String filename = "PatientRecords_" + System.currentTimeMillis() + ".xlsx";

        try {
            List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Patient Records");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"患者ID", "记录类型", "身高(cm)", "体重(kg)", "血压"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowNum = 1;
            ObjectMapper objectMapper = new ObjectMapper();
            for (PatientRecord record : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(record.getPatientIdentifier());
                row.createCell(1).setCellValue(record.getRecordType());

                try {
                    Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), Map.class);
                    row.createCell(2).setCellValue(String.valueOf(recordData.getOrDefault("height_cm", "")));
                    row.createCell(3).setCellValue(String.valueOf(recordData.getOrDefault("weight_kg", "")));
                    row.createCell(4).setCellValue(String.valueOf(recordData.getOrDefault("blood_pressure", "")));
                } catch (Exception e) {
                    row.createCell(2).setCellValue(record.getRecordData());
                }
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + filename);

            workbook.write(response.getOutputStream());
            workbook.close();

            logOperation(currentUserId, currentUsername, "DATA_EXPORT",
                    "成功导出 " + records.size() + " 条患者记录到文件 '" + filename + "'。", "SUCCESS");

        } catch (Exception e) {
            logOperation(currentUserId, currentUsername, "DATA_EXPORT",
                    "导出患者记录失败: " + e.getMessage(), "FAILED");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public StatisticsDto getStatistics() {
        // ... (此方法代码不变)
        List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));

        if (records.isEmpty()) {
            return new StatisticsDto(0, 0, 0);
        }

        double totalHeight = 0;
        double totalWeight = 0;
        int validRecordsCount = 0;
        ObjectMapper objectMapper = new ObjectMapper();

        for (PatientRecord record : records) {
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});

                Object heightObj = recordData.get("height_cm");
                Object weightObj = recordData.get("weight_kg");

                if (heightObj instanceof Number && weightObj instanceof Number) {
                    totalHeight += ((Number) heightObj).doubleValue();
                    totalWeight += ((Number) weightObj).doubleValue();
                    validRecordsCount++;
                }
            } catch (IOException e) {
                log.error("Failed to parse recordData for recordId: " + record.getRecordId(), e);
            }
        }

        long totalRecords = records.size();
        double averageHeight = (validRecordsCount > 0) ? totalHeight / validRecordsCount : 0;
        double averageWeight = (validRecordsCount > 0) ? totalWeight / validRecordsCount : 0;

        averageHeight = Double.parseDouble(String.format("%.2f", averageHeight));
        averageWeight = Double.parseDouble(String.format("%.2f", averageWeight));

        return new StatisticsDto(totalRecords, averageHeight, averageWeight);
    }

    @Override
    public List<GroupedStatisticsDto> getGroupedStatistics() {
        // ... (此方法代码不变)
        List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, List<PatientRecord>> groupedRecords = records.stream()
                .collect(Collectors.groupingBy(PatientRecord::getRecordType));

        List<GroupedStatisticsDto> resultList = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        for (Map.Entry<String, List<PatientRecord>> entry : groupedRecords.entrySet()) {
            String recordType = entry.getKey();
            List<PatientRecord> group = entry.getValue();

            double totalHeight = 0;
            double totalWeight = 0;
            int validRecordsCount = 0;

            for (PatientRecord record : group) {
                try {
                    Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                    Object heightObj = recordData.get("height_cm");
                    Object weightObj = recordData.get("weight_kg");

                    if (heightObj instanceof Number && weightObj instanceof Number) {
                        totalHeight += ((Number) heightObj).doubleValue();
                        totalWeight += ((Number) weightObj).doubleValue();
                        validRecordsCount++;
                    }
                } catch (IOException e) {
                    log.error("Failed to parse recordData for recordId: " + record.getRecordId(), e);
                }
            }

            double averageHeight = (validRecordsCount > 0) ? totalHeight / validRecordsCount : 0;
            double averageWeight = (validRecordsCount > 0) ? totalWeight / validRecordsCount : 0;

            GroupedStatisticsDto dto = new GroupedStatisticsDto();
            dto.setGroupKey(recordType);
            dto.setTotalRecords(group.size());
            dto.setAverageHeight(Double.parseDouble(String.format("%.2f", averageHeight)));
            dto.setAverageWeight(Double.parseDouble(String.format("%.2f", averageWeight)));
            resultList.add(dto);
        }

        return resultList;
    }

    @Override
    public DataCleansingResultDto cleansePatientRecords() {
        // 1. 获取所有未删除的记录
        List<PatientRecord> allRecords = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));

        List<Long> invalidRecordIds = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        // 2. 遍历并检查每条记录
        for (PatientRecord record : allRecords) {
            boolean isValid = true;
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                Object heightObj = recordData.get("height_cm");
                Object weightObj = recordData.get("weight_kg");

                // 规则：身高和体重必须是正数
                if (heightObj instanceof Number) {
                    if (((Number) heightObj).doubleValue() <= 0) {
                        isValid = false;
                    }
                } else {
                    isValid = false; // 如果不存在或类型不對，也视为无效
                }

                if (weightObj instanceof Number) {
                    if (((Number) weightObj).doubleValue() <= 0) {
                        isValid = false;
                    }
                } else {
                    isValid = false; // 如果不存在或类型不對，也视为无效
                }

            } catch (IOException e) {
                isValid = false; // JSON解析失败的记录也是无效的
                log.error("Failed to parse recordData during cleansing for recordId: " + record.getRecordId(), e);
            }

            if (!isValid) {
                invalidRecordIds.add(record.getRecordId());
            }
        }

        // 3. 构建返回结果
        DataCleansingResultDto result = new DataCleansingResultDto();
        result.setTotalRecordsChecked(allRecords.size());
        result.setInvalidRecordsFound(invalidRecordIds.size());
        result.setInvalidRecordIds(invalidRecordIds);
        result.setMessage("数据清洗检查完成。共发现 " + invalidRecordIds.size() + " 条不合规记录。");

        // 记录操作日志
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        logOperation(Long.parseLong(userDetails.getUsername()), "", "DATA_CLEANSING",
                "执行数据清洗，检查了 " + allRecords.size() + " 条记录，发现 " + invalidRecordIds.size() + " 条无效记录。", "SUCCESS");

        return result;
    }

    // 辅助方法，用于记录操作日志
    private void logOperation(Long userId, String username, String type, String details, String status) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(username);
        log.setOperationType(type);
        log.setOperationDetails(details);
        log.setOperationStatus(status);
        log.setOperationTime(LocalDateTime.now());
        operationLogService.save(log);
    }
}