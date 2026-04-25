package com.lab.reservation.controller;

import com.lab.reservation.dto.BatchDeleteDTO;
import com.lab.reservation.dto.NotificationDTO;
import com.lab.reservation.service.NotificationService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 通知控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController extends BaseController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * 获取用户通知（分页）
     */
    @GetMapping
    public ResponseResult<Page<NotificationDTO>> getNotifications(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Boolean isRead,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            Authentication authentication) {
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<NotificationDTO> notifications = notificationService.getUserNotifications(
            username, type, isRead, pageable);
        return success(notifications);
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public ResponseResult<Long> getUnreadCount(Authentication authentication) {
        String username = authentication.getName();
        Long count = notificationService.getUnreadCount(username);
        return success(count);
    }

    /**
     * 标记为已读
     */
    @PutMapping("/{id}/read")
    public ResponseResult<Void> markAsRead(@PathVariable Long id, 
                                          Authentication authentication) {
        String username = authentication.getName();
        notificationService.markAsRead(id, username);
        return success();
    }

    /**
     * 标记所有为已读
     */
    @PutMapping("/read-all")
    public ResponseResult<Void> markAllAsRead(Authentication authentication) {
        String username = authentication.getName();
        notificationService.markAllAsRead(username);
        return success();
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteNotification(@PathVariable Long id,
                                                   Authentication authentication) {
        String username = authentication.getName();
        notificationService.deleteNotification(id, username);
        return success();
    }

    /**
     * 批量删除通知
     */
    @DeleteMapping
    public ResponseResult<Void> batchDeleteNotifications(@Valid @RequestBody BatchDeleteDTO dto,
                                                        Authentication authentication) {
        String username = authentication.getName();
        notificationService.batchDeleteNotifications(dto.getIds(), username);
        return success();
    }
}

