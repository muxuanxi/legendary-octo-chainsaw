package com.lab.reservation.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.reservation.entity.SystemLog;
import com.lab.reservation.entity.User;
import com.lab.reservation.repository.SystemLogRepository;
import com.lab.reservation.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志切面
 * 使用@Aspect记录操作日志，记录请求参数、响应结果、执行时间，异步保存到数据库
 * 
 * @author System
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private SystemLogRepository systemLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 定义切点：所有Controller类的方法
     */
    @Pointcut("execution(* com.lab.reservation.controller..*.*(..))")
    public void controllerPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("controllerPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            // 执行目标方法
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            // 记录日志
            try {
                saveLog(joinPoint, result, exception, System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                logger.error("保存操作日志失败", e);
            }
        }
    }

    /**
     * 异步保存日志
     */
    @Async
    protected void saveLog(ProceedingJoinPoint joinPoint, Object result, Exception exception, long executionTime) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();

            SystemLog systemLog = new SystemLog();
            
            // 获取用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() 
                && !"anonymousUser".equals(authentication.getName())) {
                try {
                    User user = userRepository.findByUsernameAndDeletedFalse(authentication.getName())
                        .orElse(null);
                    systemLog.setUser(user);
                } catch (Exception e) {
                    logger.warn("获取用户信息失败: {}", e.getMessage());
                }
            }

            // 获取方法信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = method.getName();
            systemLog.setOperation(className + "." + methodName);

            // 请求信息
            systemLog.setRequestUrl(request.getRequestURI());
            systemLog.setRequestMethod(request.getMethod());
            systemLog.setIpAddress(getClientIpAddress(request));
            systemLog.setBrowserInfo(request.getHeader("User-Agent"));

            // 请求参数
            try {
                Object[] args = joinPoint.getArgs();
                Map<String, Object> params = new HashMap<>();
                String[] paramNames = signature.getParameterNames();
                for (int i = 0; i < args.length; i++) {
                    // 跳过HttpServletRequest和HttpServletResponse等对象
                    if (args[i] != null && !isExcludedType(args[i].getClass())) {
                        params.put(paramNames[i], args[i]);
                    }
                }
                if (!params.isEmpty()) {
                    systemLog.setRequestParams(objectMapper.writeValueAsString(params));
                }
            } catch (Exception e) {
                logger.warn("记录请求参数失败: {}", e.getMessage());
            }

            // 响应结果
            try {
                if (exception != null) {
                    systemLog.setResponseResult("异常: " + exception.getMessage());
                } else if (result != null) {
                    // 只记录部分响应内容，避免日志过大
                    String resultStr = objectMapper.writeValueAsString(result);
                    if (resultStr.length() > 1000) {
                        resultStr = resultStr.substring(0, 1000) + "...";
                    }
                    systemLog.setResponseResult(resultStr);
                }
            } catch (Exception e) {
                logger.warn("记录响应结果失败: {}", e.getMessage());
            }

            // 执行时间
            systemLog.setExecutionTime((int) executionTime);
            systemLog.setOperationTime(LocalDateTime.now());

            // 异步保存
            systemLogRepository.save(systemLog);
        } catch (Exception e) {
            logger.error("保存操作日志异常", e);
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 判断是否为需要排除的类型
     */
    private boolean isExcludedType(Class<?> clazz) {
        String className = clazz.getName();
        return className.startsWith("jakarta.servlet.") ||
               className.startsWith("org.springframework.web.") ||
               className.startsWith("org.springframework.security.") ||
               className.startsWith("org.springframework.validation.");
    }
}

