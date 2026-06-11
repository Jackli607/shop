package com.nancy.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*
* 专门用来封装分页对象
* */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageInfo<T> {
    //总条数
    private Long total = 0L;
    //当前页面显示数据
    private List<T> rows;
}
