package com.lab.reservation.job;

import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.User;
import com.lab.reservation.repository.ReservationRepository;
import com.lab.reservation.repository.UserRepository;
import com.lab.reservation.websocket.NotificationWebSocketHandler;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约审批超时提醒任务
 * 检查超过24小时未审批的预约，提醒审批人及时处理
 * 
 * @author System
 */
public class ApprovalTimeoutReminderJob extends BaseJob {

    private static final Logger logger = LoggerFactory.getLogger(ApprovalTimeoutReminderJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        ReservationRepository reservationRepository = getBean(ReservationRepository.class);
        UserRepository userRepository = getBean(UserRepository.class);
        NotificationWebSocketHandler notificationWebSocketHandler = getBean(NotificationWebSocketHandler.class);
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime twentyFourHoursAgo = now.minusHours(24);

            // 查询超过24小时未审批的预约（状态为待审核）
            List<Reservation> pendingReservations = reservationRepository
                .findByStatusAndDeletedFalse(0)
                .stream()
                .filter(r -> r.getCreateTime().isBefore(twentyFourHoursAgo))
                .collect(Collectors.toList());

            logger.info("检查到 {} 条超过24小时未审批的预约", pendingReservations.size());

            for (Reservation reservation : pendingReservations) {
                // 获取实验室管理员或教师
                User approver = reservation.getLaboratory().getAdmin();
                
                if (approver == null) {
                    // 如果没有管理员，查找所有教师角色用户
                    List<User> teachers = userRepository.findAll()
                        .stream()
                        .filter(u -> !u.getDeleted() && 
                            u.getRole() != null && 
                            "TEACHER".equals(u.getRole().getRoleCode()))
                        .collect(Collectors.toList());
                    
                    // 发送给所有教师
                    for (User teacher : teachers) {
                        sendApprovalReminder(teacher, reservation, notificationWebSocketHandler);
                    }
                } else {
                    sendApprovalReminder(approver, reservation, notificationWebSocketHandler);
                }
            }
        } catch (Exception e) {
            logger.error("执行预约审批超时提醒任务失败", e);
            throw new JobExecutionException(e);
        }
    }

    private void sendApprovalReminder(User approver, Reservation reservation, NotificationWebSocketHandler notificationWebSocketHandler) {
        String title = "预约审批提醒";
        String content = String.format("您有预约需要审批：用户【%s】预约了实验室【%s】，预约时间：%s 至 %s，请及时处理。",
            reservation.getUser().getRealName() != null ? 
                reservation.getUser().getRealName() : reservation.getUser().getUsername(),
            reservation.getLaboratory().getLabName(),
            reservation.getStartTime().toString(),
            reservation.getEndTime().toString());

        notificationWebSocketHandler.createAndSendNotification(
            approver.getId(),
            title,
            content,
            2, // 审批通知类型
            reservation.getId()
        );

        logger.info("已发送审批提醒通知给用户: {}", approver.getUsername());
    }
}

