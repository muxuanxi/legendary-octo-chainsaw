package com.lab.reservation.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 日志切面类
 * 
 * @author System
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * 定义切点：所有Controller层的方法
     */
    @Pointcut("execution(* com.lab.reservation.controller..*(..))")
    public void controllerPointcut() {
    }

    /**
     * 方法执行前记录日志
     */
    @Before("controllerPointcut()")
    public void logBefore(JoinPoint joinPoint) {
        logger.info("执行方法: {}.{}() 参数: {}", 
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            Arrays.toString(joinPoint.getArgs()));
    }

    /**
     * 方法执行后记录日志
     */
    @AfterReturning(pointcut = "controllerPointcut()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("方法执行完成: {}.{}() 返回值: {}", 
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            result);
    }

    /**
     * 方法抛出异常时记录日志
     */
    @AfterThrowing(pointcut = "controllerPointcut()", throwing = "error")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        logger.error("方法执行异常: {}.{}() 异常: {}", 
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            error.getMessage(), error);
    }

    /**
     * 环绕通知：记录方法执行时间
     */
    @Around("controllerPointcut()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object proceed = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;
        logger.info("方法执行耗时: {}.{}() 耗时: {} ms", 
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            executionTime);
        return proceed;
    }
}

