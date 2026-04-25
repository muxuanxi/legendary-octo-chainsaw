package com.lab.reservation.config;

import com.lab.reservation.job.ApprovalTimeoutReminderJob;
import com.lab.reservation.job.EquipmentReturnReminderJob;
import com.lab.reservation.job.ReservationReminderJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz定时任务配置
 * 
 * @author System
 */
@Configuration
public class QuartzConfig {

    /**
     * 预约前提醒任务配置
     * 每隔30分钟执行一次
     */
    @Bean
    public JobDetail reservationReminderJobDetail() {
        return JobBuilder.newJob(ReservationReminderJob.class)
                .withIdentity("reservationReminderJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger reservationReminderTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(reservationReminderJobDetail())
                .withIdentity("reservationReminderTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInMinutes(30)
                        .repeatForever())
                .build();
    }

    /**
     * 设备归还提醒任务配置
     * 每天凌晨1点执行
     */
    @Bean
    public JobDetail equipmentReturnReminderJobDetail() {
        return JobBuilder.newJob(EquipmentReturnReminderJob.class)
                .withIdentity("equipmentReturnReminderJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger equipmentReturnReminderTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(equipmentReturnReminderJobDetail())
                .withIdentity("equipmentReturnReminderTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 1 * * ?")) // 每天凌晨1点
                .build();
    }

    /**
     * 预约审批超时提醒任务配置
     * 每天上午9点和下午3点执行
     */
    @Bean
    public JobDetail approvalTimeoutReminderJobDetail() {
        return JobBuilder.newJob(ApprovalTimeoutReminderJob.class)
                .withIdentity("approvalTimeoutReminderJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger approvalTimeoutReminderTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(approvalTimeoutReminderJobDetail())
                .withIdentity("approvalTimeoutReminderTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 9,15 * * ?")) // 每天9点和15点
                .build();
    }
}

