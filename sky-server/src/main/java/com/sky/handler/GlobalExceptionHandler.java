package com.sky.handler;

import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Set;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获SQL约束 violation 异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionhander(SQLIntegrityConstraintViolationException ex){
        if(ex.getMessage().contains("Duplicate entry")){
            log.error("数据重复：{}", ex.getMessage());
            String[] split = ex.getMessage().split(" ");
            String msg = split[2]+"已存在";
            return Result.error(msg);
        }
        return Result.error("其他未知错误");
    }

    /**
     * 捕获请求体解析异常（如@RequestBody缺失）
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(HttpMessageNotReadableException ex){
        log.error("请求体解析失败：{}", ex.getMessage());
        return Result.error("请求参数格式错误或缺少请求体");
    }

    /**
     * 捕获HTTP方法不匹配异常
     */
    @ExceptionHandler
    public Result exceptionHandler(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        Set<org.springframework.http.HttpMethod> supportedMethods = ex.getSupportedHttpMethods();
        log.error("请求方法不支持 - URL: {}, 请求方法: {}, 支持的方法: {}",
                request.getRequestURI(), ex.getMethod(), supportedMethods);
        String msg = String.format("接口 %s 不支持 %s 请求，支持的方法: %s",
                request.getRequestURI(), ex.getMethod(), supportedMethods);
        return Result.error(msg);
    }

    /**
     * 捕获其他未处理的异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(Exception ex, HttpServletRequest request) {
        log.error("未知异常 - URL: {}, 异常: {}", request.getRequestURI(), ex.getMessage(), ex);
        return Result.error("服务器内部错误，请稍后重试");
    }

}
