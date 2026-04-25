package com.lab.reservation.dto;

/**
 * 学期预约统计DTO
 * 
 * @author System
 */
public class SemesterReservationStatisticsDTO {

    private Long labId;
    private String labName;
    private String labNumber;
    private Long reservationCount; // 预约次数

    public SemesterReservationStatisticsDTO() {
    }

    // Getters and Setters
    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getLabNumber() {
        return labNumber;
    }

    public void setLabNumber(String labNumber) {
        this.labNumber = labNumber;
    }

    public Long getReservationCount() {
        return reservationCount;
    }

    public void setReservationCount(Long reservationCount) {
        this.reservationCount = reservationCount;
    }
}

