// healthDataBackend/src/main/java/com/cdut/healthdatabackend/dto/UserUpdateDto.java
package com.cdut.healthdatabackend.dto;

public class UserUpdateDto {
    private String email;
    private String phoneNumber;
    private String oldPassword;
    private String newPassword;

    // --- Getters and Setters ---
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}