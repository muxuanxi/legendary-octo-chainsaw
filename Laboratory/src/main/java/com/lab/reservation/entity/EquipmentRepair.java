package com.lab.reservation.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备维修记录实体类
 * 
 * @author System
 */
@Entity
@Table(name = "equipment_repair")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EquipmentRepair extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(name = "repair_person", length = 50)
    private String repairPerson;

    @Column(name = "repair_time", nullable = false)
    private LocalDateTime repairTime;

    @Column(name = "repair_cost", precision = 10, scale = 2)
    private BigDecimal repairCost = BigDecimal.ZERO;

    @Column(name = "repair_description", columnDefinition = "TEXT")
    private String repairDescription;

    @Column(name = "status", nullable = false)
    private Integer status = 0; // 0-维修中，1-已完成，2-已取消

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Version
    @Column(name = "version")
    private Integer version = 0;

    // Getters and Setters
    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    public String getRepairPerson() {
        return repairPerson;
    }

    public void setRepairPerson(String repairPerson) {
        this.repairPerson = repairPerson;
    }

    public LocalDateTime getRepairTime() {
        return repairTime;
    }

    public void setRepairTime(LocalDateTime repairTime) {
        this.repairTime = repairTime;
    }

    public BigDecimal getRepairCost() {
        return repairCost;
    }

    public void setRepairCost(BigDecimal repairCost) {
        this.repairCost = repairCost;
    }

    public String getRepairDescription() {
        return repairDescription;
    }

    public void setRepairDescription(String repairDescription) {
        this.repairDescription = repairDescription;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(LocalDateTime completeTime) {
        this.completeTime = completeTime;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}

