package com.nancy.util;

import com.nancy.constant.CodeMsgConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private String code;
    private String msg;
    private T data;

    public Result(CodeMsgConstant codeMsgConstant, T t) {
        this.code = codeMsgConstant.getCode();
        this.msg = codeMsgConstant.getMsg();
        this.data = t;
    }

    //无参成功返回
    public static <T> Result<T> success() {
        return new Result<>(CodeMsgConstant.success, null);
    }

    //成功带数据返回
    public static <T> Result<T> success(T data) {
        return new Result<>(CodeMsgConstant.success, data);
    }

    //失败无参返回
    public static <T> Result<T> fail() {
        return new Result<>(CodeMsgConstant.fail, null);
    }

    public static <T> Result<T> fail(String code, String message) {
        return new Result<>(code, message, (T) null);
    }

    public static <T> Result<T> fail(CodeMsgConstant codeMsgConstant) {
        return new Result<>(codeMsgConstant,null);
    }
}
