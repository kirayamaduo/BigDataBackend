package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.mapper.PatientRecordTagMapper;
import com.cdut.healthdatabackend.pojo.PatientRecordTag;
import com.cdut.healthdatabackend.service.PatientRecordTagService;
import org.springframework.stereotype.Service;

@Service
public class PatientRecordTagServiceImpl extends ServiceImpl<PatientRecordTagMapper, PatientRecordTag> implements PatientRecordTagService {
}