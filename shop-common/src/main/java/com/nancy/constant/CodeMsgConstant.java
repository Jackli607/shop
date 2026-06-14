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
    password_error("30000","密码错误");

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
