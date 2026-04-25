package com.lab.reservation.repository;

import com.lab.reservation.entity.EquipmentRepair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * 设备维修Repository
 * 
 * @author System
 */
@Repository
public interface EquipmentRepairRepository extends JpaRepository<EquipmentRepair, Long>, JpaSpecificationExecutor<EquipmentRepair> {

    /**
     * 统计指定时间段内的维修次数
     */
    @Query("SELECT COUNT(r) FROM EquipmentRepair r WHERE r.equipment.id = :equipmentId " +
           "AND r.deleted = false AND r.repairTime >= :startDate AND r.repairTime <= :endDate")
    Long countRepairsByEquipmentAndDateRange(
        @Param("equipmentId") Long equipmentId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * 统计指定时间段内的总维修费用
     */
    @Query("SELECT COALESCE(SUM(r.repairCost), 0) FROM EquipmentRepair r WHERE r.equipment.id = :equipmentId " +
           "AND r.deleted = false AND r.repairTime >= :startDate AND r.repairTime <= :endDate")
    java.math.BigDecimal sumRepairCostByEquipmentAndDateRange(
        @Param("equipmentId") Long equipmentId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}

