package com.lab.reservation.dto;

import java.io.Serializable;

/**
 * 基础DTO类
 * 
 * @author System
 */
public abstract class BaseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

