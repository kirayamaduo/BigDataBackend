package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.common.exception.ServiceException;
import com.cdut.healthdatabackend.mapper.PatientRecordMapper;
import com.cdut.healthdatabackend.pojo.OperationLog;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.service.OperationLogService;
import com.cdut.healthdatabackend.service.PatientRecordService;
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

@Service
public class PatientRecordServiceImpl extends ServiceImpl<PatientRecordMapper, PatientRecord> implements PatientRecordService {

    @Autowired
    private OperationLogService operationLogService;

    @Override
    @Transactional
    public int importRecordsFromExcel(MultipartFile file) {
        // 获取当前操作的用户信息
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long currentUserId = Long.parseLong(userDetails.getUsername());
        String currentUsername = ""; // 实际项目中可以从user service查询

        // 用于存放从Excel读取的记录
        List<PatientRecord> records = new ArrayList<>();
        String filename = file.getOriginalFilename();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表
            ObjectMapper objectMapper = new ObjectMapper();

            // 从第二行开始遍历（跳过表头）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                PatientRecord record = new PatientRecord();
                // 假设Excel列顺序为: 0-患者ID, 1-记录类型, 2-身高, 3-体重, 4-血压
                String patientIdentifier = row.getCell(0).getStringCellValue();
                String recordType = row.getCell(1).getStringCellValue();

                // 将体征数据构建为Map，以便序列化为JSON
                Map<String, Object> recordData = new LinkedHashMap<>();
                recordData.put("height_cm", row.getCell(2).getNumericCellValue());
                recordData.put("weight_kg", row.getCell(3).getNumericCellValue());
                recordData.put("blood_pressure", row.getCell(4).getStringCellValue());

                record.setPatientIdentifier(patientIdentifier);
                record.setRecordType(recordType);
                record.setRecordData(objectMapper.writeValueAsString(recordData)); // 将Map转为JSON字符串
                record.setCreatedByUserId(currentUserId);
                record.setCreateTime(LocalDateTime.now());
                record.setUpdateTime(LocalDateTime.now());
                record.setIsDeleted(0);

                records.add(record);
            }

            // 使用MyBatis-Plus的saveBatch进行高效批量插入
            if (!records.isEmpty()) {
                this.saveBatch(records);
            }

            // 记录成功的操作日志
            logOperation(currentUserId, currentUsername, "DATA_IMPORT",
                    "成功导入文件 '" + filename + "', 共 " + records.size() + " 条记录。", "SUCCESS");

            return records.size();

        } catch (Exception e) {
            // 记录失败的操作日志
            logOperation(currentUserId, currentUsername, "DATA_IMPORT",
                    "导入文件 '" + filename + "' 失败: " + e.getMessage(), "FAILED");
            // 抛出业务异常，触发事务回滚
            throw new ServiceException(500, "文件解析或数据导入失败: " + e.getMessage());
        }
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

    @Override
    public void exportRecordsToExcel(HttpServletResponse response) throws IOException {
        // 获取当前操作的用户信息
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long currentUserId = Long.parseLong(userDetails.getUsername());
        String currentUsername = ""; // 实际项目中可以从user service查询

        String filename = "PatientRecords_" + System.currentTimeMillis() + ".xlsx";

        try {
            // 1. 从数据库查询所有未被删除的患者记录
            List<PatientRecord> records = this.list(new QueryWrapper<PatientRecord>().eq("is_deleted", 0));

            // 2. 创建一个新的Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Patient Records");

            // 3. 创建表头行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"患者ID", "记录类型", "身高(cm)", "体重(kg)", "血压"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // 4. 填充数据行
            int rowNum = 1;
            ObjectMapper objectMapper = new ObjectMapper();
            for (PatientRecord record : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(record.getPatientIdentifier());
                row.createCell(1).setCellValue(record.getRecordType());

                // 解析JSON数据
                try {
                    Map<String, Object> recordData = objectMapper.readValue(record.getRecordData(), Map.class);
                    row.createCell(2).setCellValue(String.valueOf(recordData.getOrDefault("height_cm", "")));
                    row.createCell(3).setCellValue(String.valueOf(recordData.getOrDefault("weight_kg", "")));
                    row.createCell(4).setCellValue(String.valueOf(recordData.getOrDefault("blood_pressure", "")));
                } catch (Exception e) {
                    // 如果JSON解析失败，可以填入原始JSON字符串或留空
                    row.createCell(2).setCellValue(record.getRecordData());
                }
            }

            // 5. 设置HTTP响应头，告诉浏览器这是一个文件下载请求
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + filename);

            // 6. 将工作簿内容写入响应的输出流
            workbook.write(response.getOutputStream());
            workbook.close();

            // 7. 记录成功的操作日志
            logOperation(currentUserId, currentUsername, "DATA_EXPORT",
                    "成功导出 " + records.size() + " 条患者记录到文件 '" + filename + "'。", "SUCCESS");

        } catch (Exception e) {
            // 记录失败的操作日志
            logOperation(currentUserId, currentUsername, "DATA_EXPORT",
                    "导出患者记录失败: " + e.getMessage(), "FAILED");
            // 注意：因为这里直接操作response的输出流，所以不向上抛出业务异常，
            // 而是确保在异常发生时日志能被记录。
            // 可以在这里设置一个错误的响应状态码，如果需要的话。
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}