package com.nancy.util;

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

    //无参成功返回
    public static <T> Result<T> success(){
        return new Result<>("200","操作成功",null);
    }
    //成功带数据返回
    public static <T> Result<T> success(T data){
        return new Result<>("200","操作成功",data);
    }

    //失败无参返回
    public static <T> Result<T> fail(){
        return new Result<>("500","操作失败",null);
    }

}
