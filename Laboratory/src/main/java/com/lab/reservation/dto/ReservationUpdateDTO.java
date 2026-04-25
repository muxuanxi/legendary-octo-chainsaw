package com.lab.reservation.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 预约更新DTO
 * 
 * @author System
 */
public class ReservationUpdateDTO {

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Size(max = 500, message = "预约用途长度不能超过500个字符")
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

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}

