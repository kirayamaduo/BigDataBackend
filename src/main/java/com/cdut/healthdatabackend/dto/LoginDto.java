package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class LoginDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userName;
    private String password;
    private String verificationCode; // 新增字段

    // --- Getters and Setters ---

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
}