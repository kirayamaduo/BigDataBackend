package com.cdut.healthdatabackend.dto;

import com.cdut.healthdatabackend.pojo.PatientRecord;
import java.io.Serializable;
import java.util.List;

public class DataCleansingResultDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalRecordsChecked;
    private long invalidRecordsFound;
    private List<Long> invalidRecordIds;
    private String message;

    // --- Getters and Setters ---

    public long getTotalRecordsChecked() {
        return totalRecordsChecked;
    }

    public void setTotalRecordsChecked(long totalRecordsChecked) {
        this.totalRecordsChecked = totalRecordsChecked;
    }

    public long getInvalidRecordsFound() {
        return invalidRecordsFound;
    }

    public void setInvalidRecordsFound(long invalidRecordsFound) {
        this.invalidRecordsFound = invalidRecordsFound;
    }

    public List<Long> getInvalidRecordIds() {
        return invalidRecordIds;
    }

    public void setInvalidRecordIds(List<Long> invalidRecordIds) {
        this.invalidRecordIds = invalidRecordIds;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}