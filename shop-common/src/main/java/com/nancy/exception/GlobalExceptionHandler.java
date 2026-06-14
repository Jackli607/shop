package com.nancy.exception;

import com.nancy.util.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //系统异常
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception exception){
        exception.printStackTrace();
        return Result.fail();
    }

    //处理自定义业务异常
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException businessException){
        businessException.printStackTrace();
        return Result.fail(businessException.getCode(),businessException.getMessage());
    }
}
