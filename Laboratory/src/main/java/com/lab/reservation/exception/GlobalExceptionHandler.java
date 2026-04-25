package com.lab.reservation.exception;

import com.lab.reservation.utils.ResponseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 处理业务异常、认证授权异常、参数验证异常，统一响应格式
 * 
 * @author System
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseResult<Object>> handleBusinessException(BusinessException ex) {
        logger.error("业务异常: {}", ex.getMessage(), ex);
        
        return ResponseEntity
                .status(ex.getHttpStatus().value())
                .body(ResponseResult.error(ex.getCode(), ex.getMessage()));
    }

    /**
     * 处理认证异常
     */
    @ExceptionHandler({AuthenticationException.class, InsufficientAuthenticationException.class})
    public ResponseEntity<ResponseResult<Object>> handleAuthenticationException(AuthenticationException ex) {
        logger.warn("认证异常: {}", ex.getMessage());
        
        String message = "认证失败，请重新登录";
        if (ex instanceof BadCredentialsException) {
            message = "用户名或密码错误";
        }
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ResponseResult.error("AUTHENTICATION_FAILED", message));
    }

    /**
     * 处理授权异常（权限不足）
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseResult<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        logger.warn("授权异常: {}", ex.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ResponseResult.error("ACCESS_DENIED", "权限不足，无法访问该资源"));
    }

    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseResult<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage != null ? errorMessage : "参数验证失败");
        });
        
        logger.warn("参数验证异常: {}", errors);
        
        return ResponseEntity
                .badRequest()
                .body(ResponseResult.error("VALIDATION_FAILED", "参数校验失败", errors));
    }

    /**
     * 处理参数绑定异常
     */
    @ExceptionHandler(org.springframework.web.bind.MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseResult<Object>> handleMissingParameterException(
            org.springframework.web.bind.MissingServletRequestParameterException ex) {
        logger.warn("缺少请求参数: {}", ex.getParameterName());
        
        return ResponseEntity
                .badRequest()
                .body(ResponseResult.error("MISSING_PARAMETER", 
                    "缺少必需参数: " + ex.getParameterName()));
    }

    /**
     * 处理类型转换异常
     */
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseResult<Object>> handleTypeMismatchException(
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex) {
        logger.warn("参数类型错误: {}", ex.getMessage());
        
        return ResponseEntity
                .badRequest()
                .body(ResponseResult.error("TYPE_MISMATCH", 
                    "参数类型错误: " + ex.getName()));
    }

    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseResult<Object>> handleGenericException(Exception ex) {
        logger.error("系统异常: {}", ex.getMessage(), ex);
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseResult.error("INTERNAL_ERROR", 
                    "系统内部错误，请联系管理员"));
    }
}

