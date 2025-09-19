package com.cdut.healthdatabackend.controller;

import com.cdut.healthdatabackend.common.result.CommonResult;
import com.cdut.healthdatabackend.pojo.DataBatch;
import com.cdut.healthdatabackend.service.DataBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class DataBatchController {

    @Autowired
    private DataBatchService dataBatchService;

    @GetMapping
    public CommonResult<List<DataBatch>> getAllBatches() {
        List<DataBatch> batches = dataBatchService.list();
        return CommonResult.success(batches);
    }
}
