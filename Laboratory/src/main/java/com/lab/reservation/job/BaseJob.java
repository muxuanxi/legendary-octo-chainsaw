package com.lab.reservation.job;

import org.quartz.Job;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

/**
 * 基础Job类，提供ApplicationContext支持
 * 
 * @author System
 */
@Component
public abstract class BaseJob implements Job, ApplicationContextAware {

    protected static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        BaseJob.applicationContext = applicationContext;
    }

    @SuppressWarnings("null")
    protected <T> T getBean(Class<T> clazz) {
        return applicationContext.getBean(clazz);
    }
}

