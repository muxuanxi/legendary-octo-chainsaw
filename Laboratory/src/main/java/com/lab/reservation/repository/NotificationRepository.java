package com.lab.reservation.repository;

import com.lab.reservation.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 通知Repository
 * 
 * @author System
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {

    /**
     * 根据用户ID和删除状态查询通知
     */
    Page<Notification> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);

    /**
     * 统计用户未读通知数量
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = false AND n.deleted = false")
    Long countUnreadByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询所有未读通知
     */
    List<Notification> findByUserIdAndIsReadFalseAndDeletedFalse(Long userId);

    /**
     * 根据用户ID和类型查询通知
     */
    Page<Notification> findByUserIdAndTypeAndDeletedFalse(Long userId, Integer type, Pageable pageable);

    /**
     * 根据用户ID和已读状态查询通知
     */
    Page<Notification> findByUserIdAndIsReadAndDeletedFalse(Long userId, Boolean isRead, Pageable pageable);
}

