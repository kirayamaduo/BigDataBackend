package com.cdut.healthdatabackend.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class DataDeduplicationResultDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalDuplicatesFound;
    private long totalRecordsRemoved;
    private String message;
    // 详细信息：key是保留的记录ID, value是因此被删除的重复记录ID列表
    private Map<Long, List<Long>> deduplicationDetails;

    // --- Getters and Setters ---

    public long getTotalDuplicatesFound() {
        return totalDuplicatesFound;
    }

    public void setTotalDuplicatesFound(long totalDuplicatesFound) {
        this.totalDuplicatesFound = totalDuplicatesFound;
    }

    public long getTotalRecordsRemoved() {
        return totalRecordsRemoved;
    }

    public void setTotalRecordsRemoved(long totalRecordsRemoved) {
        this.totalRecordsRemoved = totalRecordsRemoved;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<Long, List<Long>> getDeduplicationDetails() {
        return deduplicationDetails;
    }

    public void setDeduplicationDetails(Map<Long, List<Long>> deduplicationDetails) {
        this.deduplicationDetails = deduplicationDetails;
    }
}