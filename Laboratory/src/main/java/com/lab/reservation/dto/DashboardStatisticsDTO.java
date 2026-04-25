package com.lab.reservation.dto;

/**
 * 仪表板统计数据DTO
 * 
 * @author System
 */
public class DashboardStatisticsDTO {

    private Long todayReservations; // 今日预约数
    private Long pendingReservations; // 待审核预约数
    private Long activeBorrows; // 当前设备借用数
    private Double laboratoryUsageRate; // 实验室使用率
    private Long totalLaboratories; // 实验室总数
    private Long totalEquipments; // 设备总数
    private Long totalUsers; // 用户总数

    public DashboardStatisticsDTO() {
    }

    // Getters and Setters
    public Long getTodayReservations() {
        return todayReservations;
    }

    public void setTodayReservations(Long todayReservations) {
        this.todayReservations = todayReservations;
    }

    public Long getPendingReservations() {
        return pendingReservations;
    }

    public void setPendingReservations(Long pendingReservations) {
        this.pendingReservations = pendingReservations;
    }

    public Long getActiveBorrows() {
        return activeBorrows;
    }

    public void setActiveBorrows(Long activeBorrows) {
        this.activeBorrows = activeBorrows;
    }

    public Double getLaboratoryUsageRate() {
        return laboratoryUsageRate;
    }

    public void setLaboratoryUsageRate(Double laboratoryUsageRate) {
        this.laboratoryUsageRate = laboratoryUsageRate;
    }

    public Long getTotalLaboratories() {
        return totalLaboratories;
    }

    public void setTotalLaboratories(Long totalLaboratories) {
        this.totalLaboratories = totalLaboratories;
    }

    public Long getTotalEquipments() {
        return totalEquipments;
    }

    public void setTotalEquipments(Long totalEquipments) {
        this.totalEquipments = totalEquipments;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }
}

