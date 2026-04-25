package com.lab.reservation.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 示例定时任务
 * 
 * @author System
 */
@Component
public class ExampleScheduler extends BaseScheduler {

    /**
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000)
    public void scheduledTask() {
        logger.info("执行定时任务: {}", System.currentTimeMillis());
        execute();
    }

    @Override
    public void execute() {
        // 在这里实现具体的定时任务逻辑
        logger.info("定时任务执行中...");
    }
}

