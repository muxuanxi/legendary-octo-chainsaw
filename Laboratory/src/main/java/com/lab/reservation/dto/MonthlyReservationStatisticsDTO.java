package com.lab.reservation.dto;

/**
 * 月度预约统计DTO
 * 
 * @author System
 */
public class MonthlyReservationStatisticsDTO {

    private String date; // 日期，格式：yyyy-MM-dd
    private Long count; // 预约数量

    public MonthlyReservationStatisticsDTO() {
    }

    public MonthlyReservationStatisticsDTO(String date, Long count) {
        this.date = date;
        this.count = count;
    }

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}

