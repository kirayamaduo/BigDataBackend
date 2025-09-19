package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.mapper.DataBatchMapper;
import com.cdut.healthdatabackend.pojo.DataBatch;
import com.cdut.healthdatabackend.service.DataBatchService;
import org.springframework.stereotype.Service;

@Service
public class DataBatchServiceImpl extends ServiceImpl<DataBatchMapper, DataBatch> implements DataBatchService {
}
