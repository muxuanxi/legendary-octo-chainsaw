package com.lab.reservation.job;

import com.lab.reservation.entity.Reservation;
import com.lab.reservation.repository.ReservationRepository;
import com.lab.reservation.websocket.NotificationWebSocketHandler;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约前提醒任务
 * 每隔30分钟检查未来1小时的预约，发送提醒通知
 * 
 * @author System
 */
public class ReservationReminderJob extends BaseJob {

    private static final Logger logger = LoggerFactory.getLogger(ReservationReminderJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        ReservationRepository reservationRepository = getBean(ReservationRepository.class);
        NotificationWebSocketHandler notificationWebSocketHandler = getBean(NotificationWebSocketHandler.class);
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneHourLater = now.plusHours(1);

            // 查询未来1小时内即将开始的预约（状态为已通过）
            List<Reservation> upcomingReservations = reservationRepository
                .findByStartTimeBetweenAndStatusAndDeletedFalse(now, oneHourLater, 1);

            logger.info("检查到 {} 条即将开始的预约", upcomingReservations.size());

            for (Reservation reservation : upcomingReservations) {
                // 检查是否已经发送过提醒（可以通过relatedId和type判断）
                // 这里简化处理，实际应该检查是否已发送过
                
                String title = "预约提醒";
                String content = String.format("您预约的实验室【%s】将在1小时内开始，请做好准备。",
                    reservation.getLaboratory().getLabName());
                
                notificationWebSocketHandler.createAndSendNotification(
                    reservation.getUser().getId(),
                    title,
                    content,
                    1, // 预约提醒类型
                    reservation.getId()
                );

                logger.info("已发送预约提醒通知给用户: {}", reservation.getUser().getUsername());
            }
        } catch (Exception e) {
            logger.error("执行预约提醒任务失败", e);
            throw new JobExecutionException(e);
        }
    }
}

