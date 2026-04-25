package com.lab.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 实验室预约系统主应用类
 * 
 * @author System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class ReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationApplication.class, args);
    }
}

