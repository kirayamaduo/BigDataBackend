package com.cdut.healthdatabackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cdut.healthdatabackend.pojo.PatientRecord;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PatientRecordMapper extends BaseMapper<PatientRecord> {
    IPage<PatientRecord> selectRecordsWithTags(IPage<PatientRecord> page, @Param("recordType") String recordType, @Param("batchId") Long batchId);
}