package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class CorrelationDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String variable1;
    private String variable2;
    private double correlationCoefficient;
    private String interpretation; // 对相关系数的文字解释

    // --- Getters and Setters ---

    public String getVariable1() {
        return variable1;
    }

    public void setVariable1(String variable1) {
        this.variable1 = variable1;
    }

    public String getVariable2() {
        return variable2;
    }

    public void setVariable2(String variable2) {
        this.variable2 = variable2;
    }

    public double getCorrelationCoefficient() {
        return correlationCoefficient;
    }

    public void setCorrelationCoefficient(double correlationCoefficient) {
        this.correlationCoefficient = correlationCoefficient;
    }

    public String getInterpretation() {
        return interpretation;
    }

    public void setInterpretation(String interpretation) {
        this.interpretation = interpretation;
    }
}