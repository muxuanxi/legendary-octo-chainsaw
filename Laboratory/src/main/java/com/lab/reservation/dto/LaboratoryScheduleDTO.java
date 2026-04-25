package com.lab.reservation.dto;

import java.time.LocalDateTime;

/**
 * 实验室预约时间表DTO
 * 
 * @author System
 */
public class LaboratoryScheduleDTO {

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status; // 0-待审核，1-已通过，2-已拒绝，3-已取消
    private String userName;
    private String purpose;

    // Getters and Setters
    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}

