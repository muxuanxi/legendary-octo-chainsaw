package com.lab.reservation.repository;

import com.lab.reservation.entity.EquipmentBorrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备借用Repository
 * 
 * @author System
 */
@Repository
public interface EquipmentBorrowRepository extends JpaRepository<EquipmentBorrow, Long>, JpaSpecificationExecutor<EquipmentBorrow> {

    /**
     * 查询指定设备在指定时间段内的借用记录（借用中状态）
     */
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.equipment.id = :equipmentId " +
           "AND b.deleted = false AND b.status = 0 " +
           "AND ((b.borrowTime <= :endTime AND b.expectedReturnTime >= :startTime))")
    List<EquipmentBorrow> findActiveBorrowsByEquipmentAndTimeRange(
        @Param("equipmentId") Long equipmentId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计指定时间段内的借用次数
     */
    @Query("SELECT COUNT(b) FROM EquipmentBorrow b WHERE b.equipment.id = :equipmentId " +
           "AND b.deleted = false AND b.borrowTime >= :startDate AND b.borrowTime <= :endDate")
    Long countBorrowsByEquipmentAndDateRange(
        @Param("equipmentId") Long equipmentId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * 查询指定状态的借用记录
     */
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.status = :status AND b.deleted = false")
    List<EquipmentBorrow> findByStatusAndDeletedFalse(@Param("status") Integer status);
}

