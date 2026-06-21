package com.nancy.exception;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.util.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //系统异常
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception exception){
        String name = exception.getClass().getName();
        if("org.apache.shiro.authc.UnknownAccountException".equals(name)){
            return Result.fail(CodeMsgConstant.account_nonexistent);
        } else if ("org.apache.shiro.authc.IncorrectCredentialsException".equals(name)) {
            return Result.fail(CodeMsgConstant.password_error);
        } else if ("org.apache.shiro.authc.LockedAccountException".equals(name)) {
            return Result.fail(CodeMsgConstant.ACCOUNT_LOCKED.getCode(), exception.getMessage());
        }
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
