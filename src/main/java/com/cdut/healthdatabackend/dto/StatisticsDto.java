package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class StatisticsDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalRecords;
    private double averageHeight;
    private double averageWeight;

    // --- 构造函数, Getters 和 Setters ---

    public StatisticsDto() {
    }

    public StatisticsDto(long totalRecords, double averageHeight, double averageWeight) {
        this.totalRecords = totalRecords;
        this.averageHeight = averageHeight;
        this.averageWeight = averageWeight;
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

    @Override
    public String toString() {
        return "StatisticsDto{" +
                "totalRecords=" + totalRecords +
                ", averageHeight=" + averageHeight +
                ", averageWeight=" + averageWeight +
                '}';
    }
}