package com.lab.reservation.repository;

import com.lab.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约记录Repository
 * 
 * @author System
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    /**
     * 查询指定实验室在指定日期的预约记录
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.laboratory.id = :labId " +
           "AND r.deleted = false " +
           "AND DATE(r.startTime) = :date " +
           "ORDER BY r.startTime")
    List<Reservation> findByLaboratoryIdAndDate(
        @Param("labId") Long labId,
        @Param("date") LocalDate date
    );

    /**
     * 查询指定时间段是否有冲突的预约
     */
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.laboratory.id = :labId " +
           "AND r.deleted = false " +
           "AND r.status = 1 " +
           "AND r.id != COALESCE(:excludeId, -1) " +
           "AND ((r.startTime < :endTime AND r.endTime > :startTime))")
    boolean hasConflict(
        @Param("labId") Long labId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("excludeId") Long excludeId
    );

    /**
     * 查询指定实验室在指定月份的预约记录
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.laboratory.id = :labId " +
           "AND r.deleted = false " +
           "AND YEAR(r.startTime) = :year " +
           "AND MONTH(r.startTime) = :month " +
           "ORDER BY r.startTime")
    List<Reservation> findByLaboratoryIdAndMonth(
        @Param("labId") Long labId,
        @Param("year") int year,
        @Param("month") int month
    );

    /**
     * 统计实验室在指定时间范围内的预约次数和使用时长
     */
    @Query("SELECT r.laboratory.id, COUNT(r) as count, " +
           "SUM(TIMESTAMPDIFF(HOUR, r.startTime, r.endTime)) as hours " +
           "FROM Reservation r " +
           "WHERE r.deleted = false " +
           "AND r.status = 1 " +
           "AND r.startTime >= :startDate " +
           "AND r.endTime <= :endDate " +
           "GROUP BY r.laboratory.id")
    List<Object[]> getStatisticsByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * 查询指定时间段内指定状态的预约
     */
    @Query("SELECT r FROM Reservation r WHERE r.startTime >= :startTime " +
           "AND r.startTime <= :endTime AND r.status = :status AND r.deleted = false")
    List<Reservation> findByStartTimeBetweenAndStatusAndDeletedFalse(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("status") Integer status
    );

    /**
     * 查询指定状态的预约
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = :status AND r.deleted = false")
    List<Reservation> findByStatusAndDeletedFalse(@Param("status") Integer status);
}

