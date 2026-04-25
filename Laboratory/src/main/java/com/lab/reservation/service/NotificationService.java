package com.lab.reservation.service;

import com.lab.reservation.dto.NotificationDTO;
import com.lab.reservation.entity.Notification;
import com.lab.reservation.entity.User;
import com.lab.reservation.exception.BusinessException;
import com.lab.reservation.repository.NotificationRepository;
import com.lab.reservation.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 通知服务类
 * 
 * @author System
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                              UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    /**
     * 创建通知
     */
    @Transactional
    public Notification createNotification(Long userId, String title, String content, 
                                         Integer type, Long relatedId) {
        if (userId == null) {
            throw new BusinessException("INVALID_USER_ID", "用户ID不能为空");
        }
        User user = userRepository.findById(userId)
            .filter(u -> !u.getDeleted())
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setIsRead(false);
        notification.setSendTime(LocalDateTime.now());
        notification.setRelatedId(relatedId);
        notification.setDeleted(false);

        return notificationRepository.save(notification);
    }

    /**
     * 分页查询用户通知
     */
    public Page<NotificationDTO> getUserNotifications(String username, Integer type, 
                                                     Boolean isRead, Pageable pageable) {
        if (pageable == null) {
            throw new BusinessException("INVALID_PAGEABLE", "分页参数不能为空");
        }
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Specification<Notification> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 用户ID
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 类型筛选
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            
            // 已读状态筛选
            if (isRead != null) {
                predicates.add(cb.equal(root.get("isRead"), isRead));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<Notification> notificationPage = notificationRepository.findAll(spec, pageable);
        return notificationPage.map(this::convertToDTO);
    }

    /**
     * 获取未读通知数量
     */
    public Long getUnreadCount(String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        return notificationRepository.countUnreadByUserId(user.getId());
    }

    /**
     * 标记为已读
     */
    @Transactional
    public void markAsRead(Long id, String username) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "通知ID不能为空");
        }
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Notification notification = notificationRepository.findById(id)
            .filter(n -> !n.getDeleted())
            .orElseThrow(() -> new BusinessException("NOTIFICATION_NOT_FOUND", "通知不存在"));

        // 检查是否为当前用户的通知
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new BusinessException("PERMISSION_DENIED", "无权操作此通知");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    /**
     * 标记所有为已读
     */
    @Transactional
    public void markAllAsRead(String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        List<Notification> notifications = notificationRepository
            .findByUserIdAndIsReadFalseAndDeletedFalse(user.getId());
        
        notifications.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(notifications);
    }

    /**
     * 删除通知
     */
    @Transactional
    public void deleteNotification(Long id, String username) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "通知ID不能为空");
        }
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Notification notification = notificationRepository.findById(id)
            .filter(n -> !n.getDeleted())
            .orElseThrow(() -> new BusinessException("NOTIFICATION_NOT_FOUND", "通知不存在"));

        // 检查是否为当前用户的通知
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new BusinessException("PERMISSION_DENIED", "无权删除此通知");
        }

        notification.setDeleted(true);
        notificationRepository.save(notification);
    }

    /**
     * 批量删除通知
     */
    @Transactional
    public void batchDeleteNotifications(List<Long> ids, String username) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("INVALID_IDS", "ID列表不能为空");
        }
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        List<Notification> notifications = notificationRepository.findAllById(ids);
        
        for (Notification notification : notifications) {
            if (!notification.getDeleted() && 
                notification.getUser().getId().equals(user.getId())) {
                notification.setDeleted(true);
            }
        }
        
        notificationRepository.saveAll(notifications);
    }

    /**
     * 转换为DTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setType(notification.getType());
        dto.setIsRead(notification.getIsRead());
        dto.setSendTime(notification.getSendTime());
        dto.setRelatedId(notification.getRelatedId());
        return dto;
    }
}

