package com.lab.reservation.dto;

/**
 * 实验室使用统计DTO
 * 
 * @author System
 */
public class LaboratoryStatisticsDTO {

    private Long labId;
    private String labName;
    private String labNumber;
    private Integer totalReservations; // 总预约次数
    private Long totalHours; // 总使用时长（小时）
    private Double usageRate; // 使用率（百分比）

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

    public Integer getTotalReservations() {
        return totalReservations;
    }

    public void setTotalReservations(Integer totalReservations) {
        this.totalReservations = totalReservations;
    }

    public Long getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(Long totalHours) {
        this.totalHours = totalHours;
    }

    public Double getUsageRate() {
        return usageRate;
    }

    public void setUsageRate(Double usageRate) {
        this.usageRate = usageRate;
    }
}

