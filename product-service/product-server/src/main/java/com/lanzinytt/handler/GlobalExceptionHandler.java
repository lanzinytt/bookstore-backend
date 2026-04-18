package com.lanzinytt.handler;

import java.sql.SQLIntegrityConstraintViolationException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.lanzinytt.constant.ExceptionConstant;
import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.result.Result;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler
    public Result<Object> exceptionHandler(BaseException ex, HttpServletResponse response){
        log.error("异常信息：{}",ex.getMessage());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler
    public Result<Object> exceptuonHandler(SQLIntegrityConstraintViolationException ex){
        String catchMessage=ex.getMessage();
        if(catchMessage.contains(ExceptionConstant.DUP_ENTRY)){
            String[] split=catchMessage.split(" ");
            String key=split[2];
            String resMessage=key+MessageConstant.ACCOUNT_EXISTED;
            return Result.error(resMessage);
        }else{
            log.info(catchMessage);
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }

    @ExceptionHandler
    public Result<Object> finalExceptionHandler(Exception ex){
        log.error("系统异常：", ex);
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
