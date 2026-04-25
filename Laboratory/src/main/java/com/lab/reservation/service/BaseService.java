package com.lab.reservation.service;

import com.lab.reservation.entity.BaseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 基础Service接口
 * 
 * @author System
 */
public abstract class BaseService<T extends BaseEntity> {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
}

