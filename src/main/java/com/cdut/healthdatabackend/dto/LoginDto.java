package com.cdut.healthdatabackend.dto;

import java.io.Serializable;
//不暴露数据库实体User，用于接收登录请求
public class LoginDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userName;
    private String password;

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
}