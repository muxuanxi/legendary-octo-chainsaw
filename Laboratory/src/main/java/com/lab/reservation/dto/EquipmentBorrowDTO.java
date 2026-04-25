package com.lab.reservation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 设备借用DTO
 * 
 * @author System
 */
public class EquipmentBorrowDTO {

    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @NotNull(message = "借用时间不能为空")
    @FutureOrPresent(message = "借用时间必须是将来或现在的时间")
    private LocalDateTime borrowTime;

    @NotNull(message = "预计归还时间不能为空")
    @FutureOrPresent(message = "预计归还时间必须是将来的时间")
    private LocalDateTime expectedReturnTime;

    @Size(max = 500, message = "借用用途长度不能超过500个字符")
    private String borrowPurpose;

    // Getters and Setters
    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getExpectedReturnTime() {
        return expectedReturnTime;
    }

    public void setExpectedReturnTime(LocalDateTime expectedReturnTime) {
        this.expectedReturnTime = expectedReturnTime;
    }

    public String getBorrowPurpose() {
        return borrowPurpose;
    }

    public void setBorrowPurpose(String borrowPurpose) {
        this.borrowPurpose = borrowPurpose;
    }
}

