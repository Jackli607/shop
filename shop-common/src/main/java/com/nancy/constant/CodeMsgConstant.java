package com.nancy.constant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

//@NoArgsConstructor
//@AllArgsConstructor
public enum CodeMsgConstant {

    //成功
    success("200","操作成功"),
    //失败
    fail("500","操作失败"),
    //参数异常
    parameter_error("10000","参数异常"),
    //账号不存在
    account_nonexistent("20000","账户不存在"),
    //密码错误
    password_error("30000","密码错误"),
    //远程feign调用时出错
    FEIGN_ERROR("40000","feign调用异常"),
    //参数为空
    PARAMETER_BLANK("50000","参数为空异常"),
    //无效token
    JWTTOKEN_INVALID("60000","无效的token"),
    //未登录异常
    UNLOGIN_ERROR("70000","未登录"),
    //账号状态异常
    ACCOUNT_LOCKED("80000","账号状态异常"),
    //购物车为空
    CART_NO_GOODS("90000","购物车中没有商品");

    private String code;
    private String msg;

    CodeMsgConstant(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
