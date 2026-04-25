package com.lab.reservation.dto;

import java.time.LocalDateTime;

/**
 * 通知DTO
 * 
 * @author System
 */
public class NotificationDTO {

    private Long id;
    private String title;
    private String content;
    private Integer type; // 0-系统消息，1-预约提醒，2-审批通知，3-归还提醒
    private Boolean isRead;
    private LocalDateTime sendTime;
    private Long relatedId;

    public NotificationDTO() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }

    public Long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
    }
}

