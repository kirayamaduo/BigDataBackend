package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class GroupedStatisticsDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String groupKey; // 分组的键，这里是 record_type
    private long totalRecords;
    private double averageHeight;
    private double averageWeight;

    // --- Getters and Setters ---

    public String getGroupKey() {
        return groupKey;
    }

    public void setGroupKey(String groupKey) {
        this.groupKey = groupKey;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public double getAverageHeight() {
        return averageHeight;
    }

    public void setAverageHeight(double averageHeight) {
        this.averageHeight = averageHeight;
    }

    public double getAverageWeight() {
        return averageWeight;
    }

    public void setAverageWeight(double averageWeight) {
        this.averageWeight = averageWeight;
    }
}