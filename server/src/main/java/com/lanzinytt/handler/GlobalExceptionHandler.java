package com.lanzinytt.handler;

import java.sql.SQLIntegrityConstraintViolationException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.lanzinytt.constant.ExceptionConstant;
import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.result.Result;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    /**
     * 后端逻辑中异常处理
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result<Object> exceptionHandler(BaseException ex){
        log.error("异常信息：{}",ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 数据库mysql逻辑中异常处理
     * @param ex
     * @return
     */
    @ExceptionHandler
    //TODO 改为Object，不知道会不会错
    public Result<Object> exceptuonHandler(SQLIntegrityConstraintViolationException ex){
        String catchMessage=ex.getMessage();
        if(catchMessage.contains(ExceptionConstant.DUP_ENTRY)){
            String[] split=catchMessage.split(" ");
            String username=split[2];
            String resMessage=username+MessageConstant.ACCOUNT_EXISTED;
            return Result.error(resMessage);
        }else{
            log.info(catchMessage);
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }
    /**
     * 保险异常处理
     * @param ex
     * @return
     */
    @ExceptionHandler
        public Result<Object> finalExceptionHandler(Exception ex){
            log.error("系统异常：", ex);
            return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
