package com.lab.reservation.dto;

/**
 * 每日预约统计DTO
 * 
 * @author System
 */
public class DailyReservationStatisticsDTO {

    private String timeSlot; // 时间段，如：08:00-10:00
    private Long count; // 预约数量

    public DailyReservationStatisticsDTO() {
    }

    public DailyReservationStatisticsDTO(String timeSlot, Long count) {
        this.timeSlot = timeSlot;
        this.count = count;
    }

    // Getters and Setters
    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}

