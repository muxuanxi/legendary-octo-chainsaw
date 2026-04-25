package com.lab.reservation.dto;

/**
 * 登录响应DTO
 * 
 * @author System
 */
public class LoginResponseDTO {

    private String token;
    private UserProfileDTO userInfo;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String token, UserProfileDTO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserProfileDTO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserProfileDTO userInfo) {
        this.userInfo = userInfo;
    }
}

