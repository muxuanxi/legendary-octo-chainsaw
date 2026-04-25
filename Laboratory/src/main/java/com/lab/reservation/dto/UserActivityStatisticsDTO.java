package com.lab.reservation.dto;

/**
 * 用户活跃度统计DTO
 * 
 * @author System
 */
public class UserActivityStatisticsDTO {

    private Long userId;
    private String userName;
    private String userNumber;
    private Long reservationCount; // 预约次数
    private Integer rank; // 排名

    public UserActivityStatisticsDTO() {
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserNumber() {
        return userNumber;
    }

    public void setUserNumber(String userNumber) {
        this.userNumber = userNumber;
    }

    public Long getReservationCount() {
        return reservationCount;
    }

    public void setReservationCount(Long reservationCount) {
        this.reservationCount = reservationCount;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }
}

