package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.dto.*;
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
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PatientRecordServiceImpl extends ServiceImpl<PatientRecordMapper, PatientRecord> implements PatientRecordService {

    @Autowired
    private OperationLogService operationLogService;

    // ... (import, export, statistics, cleansing, deduplication, correlation等方法代码不变, 为节省篇幅已省略)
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
        StatisticsDto resultDto = new StatisticsDto();
        resultDto.setTotalRecords(records.size());

        if (records.isEmpty()) {
            return resultDto;
        }

        List<Double> heights = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        for (PatientRecord record : records) {
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                Object heightObj = recordData.get("height_cm");
                Object weightObj = recordData.get("weight_kg");

                if (heightObj instanceof Number) {
                    heights.add(((Number) heightObj).doubleValue());
                }
                if (weightObj instanceof Number) {
                    weights.add(((Number) weightObj).doubleValue());
                }
            } catch (IOException e) {
                log.error("Failed to parse recordData for recordId: " + record.getRecordId(), e);
            }
        }

        if (!heights.isEmpty()) {
            Collections.sort(heights);
            double heightMean = calculateMean(heights);
            resultDto.setAverageHeight(formatDouble(heightMean, 2));
            resultDto.setMedianHeight(formatDouble(calculateMedian(heights), 2));
            resultDto.setStdDevHeight(formatDouble(calculateStdDev(heights, heightMean), 2));
        }

        if (!weights.isEmpty()) {
            Collections.sort(weights);
            double weightMean = calculateMean(weights);
            resultDto.setAverageWeight(formatDouble(weightMean, 2));
            resultDto.setMedianWeight(formatDouble(calculateMedian(weights), 2));
            resultDto.setStdDevWeight(formatDouble(calculateStdDev(weights, weightMean), 2));
        }

        return resultDto;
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
        // ... (此方法代码不变)
        List<PatientRecord> allRecords = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));

        List<Long> invalidRecordIds = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        for (PatientRecord record : allRecords) {
            boolean isValid = true;
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                Object heightObj = recordData.get("height_cm");
                Object weightObj = recordData.get("weight_kg");

                if (heightObj instanceof Number) {
                    if (((Number) heightObj).doubleValue() <= 0) isValid = false;
                } else {
                    isValid = false;
                }

                if (weightObj instanceof Number) {
                    if (((Number) weightObj).doubleValue() <= 0) isValid = false;
                } else {
                    isValid = false;
                }

            } catch (IOException e) {
                isValid = false;
                log.error("Failed to parse recordData during cleansing for recordId: " + record.getRecordId(), e);
            }

            if (!isValid) {
                invalidRecordIds.add(record.getRecordId());
            }
        }

        DataCleansingResultDto result = new DataCleansingResultDto();
        result.setTotalRecordsChecked(allRecords.size());
        result.setInvalidRecordsFound(invalidRecordIds.size());
        result.setInvalidRecordIds(invalidRecordIds);
        result.setMessage("数据清洗检查完成。共发现 " + invalidRecordIds.size() + " 条不合规记录。");

        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        logOperation(Long.parseLong(userDetails.getUsername()), "", "DATA_CLEANSING",
                "执行数据清洗，检查了 " + allRecords.size() + " 条记录，发现 " + invalidRecordIds.size() + " 条无效记录。", "SUCCESS");

        return result;
    }

    @Override
    @Transactional
    public DataDeduplicationResultDto deduplicatePatientRecords() {
        // ... (此方法代码不变)
        List<PatientRecord> allRecords = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));
        Map<String, List<PatientRecord>> groupedByIdentifier = allRecords.stream()
                .collect(Collectors.groupingBy(PatientRecord::getPatientIdentifier));

        List<PatientRecord> recordsToUpdate = new ArrayList<>();
        Map<Long, List<Long>> deduplicationDetails = new HashMap<>();
        long duplicatesFound = 0;

        for (List<PatientRecord> group : groupedByIdentifier.values()) {
            if (group.size() > 1) {
                duplicatesFound += (group.size() - 1);
                group.sort(Comparator.comparing(PatientRecord::getCreateTime).reversed());

                PatientRecord recordToKeep = group.get(0);
                List<Long> removedIds = new ArrayList<>();
                for (int i = 1; i < group.size(); i++) {
                    PatientRecord recordToRemove = group.get(i);
                    recordToRemove.setIsDeleted(1);
                    recordsToUpdate.add(recordToRemove);
                    removedIds.add(recordToRemove.getRecordId());
                }
                deduplicationDetails.put(recordToKeep.getRecordId(), removedIds);
            }
        }

        if (!recordsToUpdate.isEmpty()) {
            this.updateBatchById(recordsToUpdate);
        }

        DataDeduplicationResultDto result = new DataDeduplicationResultDto();
        result.setTotalDuplicatesFound(duplicatesFound);
        result.setTotalRecordsRemoved(recordsToUpdate.size());
        result.setDeduplicationDetails(deduplicationDetails);
        result.setMessage("数据去重完成。共发现 " + duplicatesFound + " 条重复记录，移除了 " + recordsToUpdate.size() + " 条。");

        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        logOperation(Long.parseLong(userDetails.getUsername()), "", "DATA_DEDUPLICATION",
                result.getMessage(), "SUCCESS");

        return result;
    }

    @Override
    public CorrelationDto getCorrelationAnalysis() {
        // ... (此方法代码不变)
        List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));
        List<Double> heights = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        for (PatientRecord record : records) {
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                Object heightObj = recordData.get("height_cm");
                Object weightObj = recordData.get("weight_kg");

                if (heightObj instanceof Number && weightObj instanceof Number) {
                    heights.add(((Number) heightObj).doubleValue());
                    weights.add(((Number) weightObj).doubleValue());
                }
            } catch (IOException e) {
                log.error("Failed to parse recordData for correlation analysis, recordId: " + record.getRecordId(), e);
            }
        }

        if (heights.size() < 2) {
            CorrelationDto result = new CorrelationDto();
            result.setVariable1("height_cm");
            result.setVariable2("weight_kg");
            result.setCorrelationCoefficient(0);
            result.setInterpretation("数据不足，无法进行相关性分析。");
            return result;
        }

        double correlation = calculatePearsonCorrelation(heights, weights);

        CorrelationDto result = new CorrelationDto();
        result.setVariable1("height_cm");
        result.setVariable2("weight_kg");
        result.setCorrelationCoefficient(formatDouble(correlation, 4));
        result.setInterpretation(interpretCorrelation(correlation));

        return result;
    }

    @Override
    public TrendAnalysisDto getWeightTrendAnalysis() {
        // 1. 获取所有有效数据
        List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map.Entry<LocalDateTime, Double>> timeWeightPairs = new ArrayList<>();

        for (PatientRecord record : records) {
            try {
                Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), new TypeReference<>() {});
                Object weightObj = recordData.get("weight_kg");
                if (weightObj instanceof Number && record.getCreateTime() != null) {
                    timeWeightPairs.add(new AbstractMap.SimpleEntry<>(record.getCreateTime(), ((Number) weightObj).doubleValue()));
                }
            } catch (IOException e) {
                log.error("Failed to parse recordData for trend analysis, recordId: " + record.getRecordId(), e);
            }
        }

        // 2. 按月份对数据进行分组和聚合
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, Double> monthlyAverageWeight = timeWeightPairs.stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey().format(formatter),
                        Collectors.averagingDouble(Map.Entry::getValue)
                ));

        // 3. 将结果转换为 TrendPointDto 列表并排序
        List<TrendPointDto> dataPoints = monthlyAverageWeight.entrySet().stream()
                .map(entry -> new TrendPointDto(entry.getKey(), formatDouble(entry.getValue(), 2)))
                .sorted(Comparator.comparing(TrendPointDto::getTimePeriod))
                .collect(Collectors.toList());

        // 4. 构建最终的返回对象
        TrendAnalysisDto result = new TrendAnalysisDto();
        result.setAnalysisName("月度平均体重趋势分析");
        result.setVariableName("weight_kg");
        result.setDataPoints(dataPoints);

        return result;
    }

    // --- 以下是私有辅助方法 ---
    private double calculatePearsonCorrelation(List<Double> x, List<Double> y) {
        int n = x.size();
        double sumX = 0.0, sumY = 0.0, sumXY = 0.0;
        double sumX2 = 0.0, sumY2 = 0.0;

        for (int i = 0; i < n; i++) {
            double xi = x.get(i);
            double yi = y.get(i);
            sumX += xi;
            sumY += yi;
            sumXY += xi * yi;
            sumX2 += xi * xi;
            sumY2 += yi * yi;
        }

        double numerator = n * sumXY - sumX * sumY;
        double denominator = Math.sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY));

        if (denominator == 0) return 0.0;
        return numerator / denominator;
    }

    private String interpretCorrelation(double r) {
        if (r > 0.8) return "极强正相关";
        if (r > 0.6) return "强正相关";
        if (r > 0.4) return "中等程度正相关";
        if (r > 0.2) return "弱正相关";
        if (r > -0.2) return "几乎不相关";
        if (r > -0.4) return "弱负相关";
        if (r > -0.6) return "中等程度负相关";
        if (r > -0.8) return "强负相关";
        return "极强负相关";
    }

    private double calculateMean(List<Double> data) {
        if (data == null || data.isEmpty()) return 0.0;
        return data.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private double calculateMedian(List<Double> sortedData) {
        if (sortedData == null || sortedData.isEmpty()) return 0.0;
        int size = sortedData.size();
        if (size % 2 == 1) {
            return sortedData.get(size / 2);
        } else {
            return (sortedData.get(size / 2 - 1) + sortedData.get(size / 2)) / 2.0;
        }
    }

    private double calculateStdDev(List<Double> data, double mean) {
        if (data == null || data.size() < 2) return 0.0;
        double sumOfSquares = data.stream()
                .mapToDouble(d -> Math.pow(d - mean, 2))
                .sum();
        return Math.sqrt(sumOfSquares / (data.size() - 1));
    }

    private double formatDouble(double value, int precision) {
        return Double.parseDouble(String.format("%." + precision + "f", value));
    }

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