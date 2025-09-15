package com.cdut.healthdatabackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PatientRecordMapper extends BaseMapper<PatientRecord> {
}