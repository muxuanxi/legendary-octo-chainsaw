package com.lab.reservation.dto;

/**
 * 设备使用统计DTO
 * 
 * @author System
 */
public class EquipmentUsageStatisticsDTO {

    private Long equipmentId;
    private String equipmentName;
    private String equipmentNumber;
    private Long borrowCount; // 借用次数
    private Long totalHours; // 总使用时长（小时）

    public EquipmentUsageStatisticsDTO() {
    }

    // Getters and Setters
    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getEquipmentNumber() {
        return equipmentNumber;
    }

    public void setEquipmentNumber(String equipmentNumber) {
        this.equipmentNumber = equipmentNumber;
    }

    public Long getBorrowCount() {
        return borrowCount;
    }

    public void setBorrowCount(Long borrowCount) {
        this.borrowCount = borrowCount;
    }

    public Long getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(Long totalHours) {
        this.totalHours = totalHours;
    }
}

