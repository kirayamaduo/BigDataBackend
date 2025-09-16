package com.cdut.healthdatabackend.dto;

import java.io.Serializable;
import java.util.List;

public class TrendAnalysisDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String analysisName;
    private String variableName;
    private List<TrendPointDto> dataPoints;

    // --- Getters and Setters ---
    public String getAnalysisName() { return analysisName; }
    public void setAnalysisName(String analysisName) { this.analysisName = analysisName; }
    public String getVariableName() { return variableName; }
    public void setVariableName(String variableName) { this.variableName = variableName; }
    public List<TrendPointDto> getDataPoints() { return dataPoints; }
    public void setDataPoints(List<TrendPointDto> dataPoints) { this.dataPoints = dataPoints; }
}