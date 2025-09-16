package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class TrendPointDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String timePeriod; // 时间点，例如 "2023-10"
    private double value;      // 该时间点对应的数值，例如平均体重

    public TrendPointDto(String timePeriod, double value) {
        this.timePeriod = timePeriod;
        this.value = value;
    }

    // --- Getters and Setters ---
    public String getTimePeriod() { return timePeriod; }
    public void setTimePeriod(String timePeriod) { this.timePeriod = timePeriod; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}