// healthDataBackend/src/main/java/com/cdut/healthdatabackend/dto/PasswordChangeDto.java
package com.cdut.healthdatabackend.dto;

public class PasswordChangeDto {
    private String verificationCode;
    private String newPassword;

    // Getters and Setters
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}