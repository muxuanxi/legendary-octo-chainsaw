package com.lab.reservation.websocket;

import com.lab.reservation.dto.NotificationDTO;
import com.lab.reservation.entity.Notification;
import com.lab.reservation.service.NotificationService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * 通知WebSocket处理器
 * 
 * @author System
 */
@Component
public class NotificationWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    public NotificationWebSocketHandler(SimpMessagingTemplate messagingTemplate,
                                       NotificationService notificationService) {
        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
    }

    /**
     * 发送通知给指定用户
     */
    public void sendNotificationToUser(Long userId, NotificationDTO notification) {
        if (notification != null) {
            messagingTemplate.convertAndSend("/queue/notifications/" + userId, notification);
        }
    }

    /**
     * 发送通知给所有用户（系统通知）
     */
    public void sendNotificationToAll(NotificationDTO notification) {
        if (notification != null) {
            messagingTemplate.convertAndSend("/topic/notifications", notification);
        }
    }

    /**
     * 创建并发送通知
     */
    public void createAndSendNotification(Long userId, String title, String content, 
                                         Integer type, Long relatedId) {
        Notification notification = notificationService.createNotification(
            userId, title, content, type, relatedId);
        
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setType(notification.getType());
        dto.setIsRead(notification.getIsRead());
        dto.setSendTime(notification.getSendTime());
        dto.setRelatedId(notification.getRelatedId());
        
        sendNotificationToUser(userId, dto);
    }
}

