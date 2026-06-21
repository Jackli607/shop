package com.nancy.util;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* 封装前端传过来的分页所需要的参数
* */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageParam<T> {
    //当前页
    private Integer currentPage = 1;
    //每页显示条数
    private Integer pageSize = 10;
    //封装模糊搜索条件的对象（前端可能用 params 或 condition）
    private T condition;
}
