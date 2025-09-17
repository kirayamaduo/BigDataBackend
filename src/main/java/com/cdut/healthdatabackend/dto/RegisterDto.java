package com.cdut.healthdatabackend.dto;

import java.io.Serializable;

public class RegisterDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userName;
    private String password;
    private String email;
    private String phoneNumber;
    private String verificationCode; // 【新增】

    // --- Getters and Setters ---
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getVerificationCode() { return verificationCode; } // 【新增】
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; } // 【新增】
}