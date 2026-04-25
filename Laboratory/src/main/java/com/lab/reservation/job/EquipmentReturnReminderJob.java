package com.lab.reservation.job;

import com.lab.reservation.entity.EquipmentBorrow;
import com.lab.reservation.repository.EquipmentBorrowRepository;
import com.lab.reservation.websocket.NotificationWebSocketHandler;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备归还提醒任务
 * 每天检查即将到期和已逾期的设备借用，发送归还提醒
 * 
 * @author System
 */
public class EquipmentReturnReminderJob extends BaseJob {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentReturnReminderJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        EquipmentBorrowRepository equipmentBorrowRepository = getBean(EquipmentBorrowRepository.class);
        NotificationWebSocketHandler notificationWebSocketHandler = getBean(NotificationWebSocketHandler.class);
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime tomorrow = now.plusDays(1);

            // 查询未归还的借用记录
            List<EquipmentBorrow> activeBorrows = equipmentBorrowRepository
                .findByStatusAndDeletedFalse(0);

            logger.info("检查到 {} 条未归还的设备借用记录", activeBorrows.size());

            for (EquipmentBorrow borrow : activeBorrows) {
                LocalDateTime expectedReturnTime = borrow.getExpectedReturnTime();
                
                if (expectedReturnTime == null) {
                    continue;
                }

                String title = null;
                String content = null;
                boolean shouldSend = false;

                // 检查是否已逾期
                if (expectedReturnTime.isBefore(now)) {
                    title = "设备归还提醒（已逾期）";
                    content = String.format("您借用的设备【%s】已逾期，请尽快归还。预计归还时间：%s",
                        borrow.getEquipment().getEquipmentName(),
                        expectedReturnTime.toString());
                    shouldSend = true;
                }
                // 检查是否即将到期（24小时内）
                else if (expectedReturnTime.isBefore(tomorrow) && expectedReturnTime.isAfter(now)) {
                    title = "设备归还提醒（即将到期）";
                    content = String.format("您借用的设备【%s】即将到期，预计归还时间：%s，请及时归还。",
                        borrow.getEquipment().getEquipmentName(),
                        expectedReturnTime.toString());
                    shouldSend = true;
                }

                if (shouldSend && title != null && content != null) {
                    notificationWebSocketHandler.createAndSendNotification(
                        borrow.getUser().getId(),
                        title,
                        content,
                        3, // 归还提醒类型
                        borrow.getId()
                    );

                    logger.info("已发送设备归还提醒通知给用户: {}", borrow.getUser().getUsername());
                }
            }
        } catch (Exception e) {
            logger.error("执行设备归还提醒任务失败", e);
            throw new JobExecutionException(e);
        }
    }
}

