package com.cdut.healthdatabackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cdut.healthdatabackend.pojo.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}