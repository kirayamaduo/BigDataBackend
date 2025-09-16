package com.cdut.healthdatabackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface PatientRecordService extends IService<PatientRecord> {

    /**
     * 从Excel文件批量导入患者记录
     * @param file 上传的Excel文件
     * @return 成功导入的记录条数
     */
    int importRecordsFromExcel(MultipartFile file);

    /**
     * 导出患者记录到Excel文件
     * @param response HTTP响应对象，用于直接写入文件流
     * @throws IOException IO异常
     */
    void exportRecordsToExcel(HttpServletResponse response) throws IOException;
}