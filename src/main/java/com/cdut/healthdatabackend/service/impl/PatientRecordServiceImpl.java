package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import com.cdut.healthdatabackend.mapper.PatientRecordMapper;
import com.cdut.healthdatabackend.service.PatientRecordService;
import org.springframework.stereotype.Service;

@Service
public class PatientRecordServiceImpl extends ServiceImpl<PatientRecordMapper, PatientRecord> implements PatientRecordService {
}