package com.lab.reservation.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 基础定时任务类
 * 
 * @author System
 */
public abstract class BaseScheduler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 执行定时任务
     */
    public abstract void execute();
}

