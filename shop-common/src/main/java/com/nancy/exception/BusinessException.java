package com.nancy.exception;

/**
 * 自定义业务异常类
 * 继承RuntimeException，属于非受检异常，无需强制try-catch
 * 用于在业务逻辑中抛出带有错误码的异常，配合全局异常处理器统一返回错误信息
 */
public class BusinessException extends RuntimeException{

    /** 业务错误码，对应CodeMsgConstant中的code */
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    /**
     * 构造方法
     * @param message 错误提示信息，会传递给父类RuntimeException
     * @param code 业务错误码
     */
    public BusinessException(String message,String code){
        super(message); // 调用父类构造，设置异常消息（通过getMessage()获取）
        this.code = code;
    }
}
