package com.lab.reservation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 设备维修DTO
 * 
 * @author System
 */
public class EquipmentRepairDTO {

    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @Size(max = 50, message = "维修人长度不能超过50个字符")
    private String repairPerson;

    @Size(max = 1000, message = "维修描述长度不能超过1000个字符")
    private String repairDescription;

    @Min(value = 0, message = "维修费用不能小于0")
    private BigDecimal repairCost;

    // Getters and Setters
    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getRepairPerson() {
        return repairPerson;
    }

    public void setRepairPerson(String repairPerson) {
        this.repairPerson = repairPerson;
    }

    public String getRepairDescription() {
        return repairDescription;
    }

    public void setRepairDescription(String repairDescription) {
        this.repairDescription = repairDescription;
    }

    public BigDecimal getRepairCost() {
        return repairCost;
    }

    public void setRepairCost(BigDecimal repairCost) {
        this.repairCost = repairCost;
    }
}

