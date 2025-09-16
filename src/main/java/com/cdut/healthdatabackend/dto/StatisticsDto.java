package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class StatisticsDto implements Serializable {

    private static final long serialVersionUID = 1L;

    // 基础统计
    private long totalRecords;

    // 身高相关统计
    private double averageHeight;
    private double medianHeight;
    private double stdDevHeight;

    // 体重相关统计
    private double averageWeight;
    private double medianWeight;
    private double stdDevWeight;


    // --- Getters and Setters ---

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

    public double getMedianHeight() {
        return medianHeight;
    }

    public void setMedianHeight(double medianHeight) {
        this.medianHeight = medianHeight;
    }

    public double getStdDevHeight() {
        return stdDevHeight;
    }

    public void setStdDevHeight(double stdDevHeight) {
        this.stdDevHeight = stdDevHeight;
    }

    public double getAverageWeight() {
        return averageWeight;
    }

    public void setAverageWeight(double averageWeight) {
        this.averageWeight = averageWeight;
    }

    public double getMedianWeight() {
        return medianWeight;
    }

    public void setMedianWeight(double medianWeight) {
        this.medianWeight = medianWeight;
    }

    public double getStdDevWeight() {
        return stdDevWeight;
    }

    public void setStdDevWeight(double stdDevWeight) {
        this.stdDevWeight = stdDevWeight;
    }
}