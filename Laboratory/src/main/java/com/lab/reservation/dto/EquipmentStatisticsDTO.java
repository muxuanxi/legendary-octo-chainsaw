package com.lab.reservation.dto;

import java.math.BigDecimal;

/**
 * 设备使用统计DTO
 * 
 * @author System
 */
public class EquipmentStatisticsDTO {

    private Long equipmentId;
    private String equipmentName;
    private String equipmentNumber;
    private Long borrowCount; // 借用次数
    private Long repairCount; // 维修次数
    private BigDecimal totalRepairCost; // 总维修费用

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

    public Long getRepairCount() {
        return repairCount;
    }

    public void setRepairCount(Long repairCount) {
        this.repairCount = repairCount;
    }

    public BigDecimal getTotalRepairCost() {
        return totalRepairCost;
    }

    public void setTotalRepairCost(BigDecimal totalRepairCost) {
        this.totalRepairCost = totalRepairCost;
    }
}

