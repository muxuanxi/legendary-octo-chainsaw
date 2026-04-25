package com.lab.reservation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 设备更新DTO
 * 
 * @author System
 */
public class EquipmentUpdateDTO {

    @Size(max = 100, message = "设备名称长度不能超过100个字符")
    private String equipmentName;

    @Size(max = 100, message = "设备型号长度不能超过100个字符")
    private String equipmentModel;

    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    private Integer status; // 0-故障，1-正常，2-维修中

    private LocalDate purchaseDate;

    private Integer warrantyPeriod;

    @Size(max = 1000, message = "描述长度不能超过1000个字符")
    private String description;

    // Getters and Setters
    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getEquipmentModel() {
        return equipmentModel;
    }

    public void setEquipmentModel(String equipmentModel) {
        this.equipmentModel = equipmentModel;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public Integer getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(Integer warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

