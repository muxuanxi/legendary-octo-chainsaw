package com.lab.reservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 定时任务配置类
 * 配置线程池、任务调度
 * 
 * @author System
 */
@Configuration
@EnableAsync
@EnableScheduling
public class TaskConfig {

    @Value("${spring.quartz.properties.org.quartz.threadPool.threadCount:10}")
    private int threadCount;

    @Value("${spring.quartz.properties.org.quartz.threadPool.threadPriority:5}")
    private int threadPriority;

    /**
     * 异步任务执行器
     * 用于@Async注解的异步方法
     * 注意：这是默认的异步执行器，@Async注解会使用这个Bean
     */
    @Bean(name = "taskExecutor")
    @org.springframework.core.annotation.Order(1)
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数
        executor.setCorePoolSize(5);
        
        // 最大线程数
        executor.setMaxPoolSize(20);
        
        // 队列容量
        executor.setQueueCapacity(200);
        
        // 线程名前缀
        executor.setThreadNamePrefix("async-task-");
        
        // 线程空闲时间（秒）
        executor.setKeepAliveSeconds(60);
        
        // 拒绝策略：调用者运行策略
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        return executor;
    }

    /**
     * 定时任务调度器
     * 用于@Scheduled注解的定时任务
     */
    @Bean(name = "taskScheduler")
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        
        // 线程池大小
        scheduler.setPoolSize(threadCount);
        
        // 线程名前缀
        scheduler.setThreadNamePrefix("scheduled-task-");
        
        // 等待所有任务结束后再关闭线程池
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间
        scheduler.setAwaitTerminationSeconds(60);
        
        scheduler.initialize();
        return scheduler;
    }

    /**
     * Quartz线程池配置
     * 用于Quartz定时任务
     */
    @Bean(name = "quartzExecutor")
    public Executor quartzExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(threadCount / 2);
        executor.setMaxPoolSize(threadCount);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("quartz-task-");
        executor.setKeepAliveSeconds(60);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        return executor;
    }
}

