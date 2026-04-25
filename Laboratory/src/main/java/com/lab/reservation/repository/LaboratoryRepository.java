package com.lab.reservation.repository;

import com.lab.reservation.entity.Laboratory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 实验室Repository
 * 
 * @author System
 */
@Repository
public interface LaboratoryRepository extends JpaRepository<Laboratory, Long>, JpaSpecificationExecutor<Laboratory> {

    /**
     * 根据实验室编号查找（未删除）
     */
    Optional<Laboratory> findByLabNumberAndDeletedFalse(String labNumber);

    /**
     * 检查实验室编号是否存在（未删除）
     */
    boolean existsByLabNumberAndDeletedFalse(String labNumber);

    /**
     * 分页查询（未删除）
     */
    @Query("SELECT l FROM Laboratory l WHERE l.deleted = false")
    Page<Laboratory> findAllNotDeleted(Pageable pageable);

    /**
     * 查询指定时间段可用的实验室
     */
    @Query("SELECT DISTINCT l FROM Laboratory l " +
           "WHERE l.deleted = false " +
           "AND l.status = 1 " +
           "AND l.capacity >= :capacity " +
           "AND l.id NOT IN (" +
           "  SELECT r.laboratory.id FROM Reservation r " +
           "  WHERE r.deleted = false " +
           "  AND r.status = 1 " +
           "  AND ((r.startTime < :endTime AND r.endTime > :startTime))" +
           ")")
    List<Laboratory> findAvailableLaboratories(
        @Param("startTime") java.time.LocalDateTime startTime,
        @Param("endTime") java.time.LocalDateTime endTime,
        @Param("capacity") Integer capacity
    );
}

