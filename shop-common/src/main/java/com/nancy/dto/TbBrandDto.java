package com.nancy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* 专门接收前端参数  dto里面的属性不一定和数据库的字段一一对应
* */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbBrandDto {
    private Long id;

    private String name;

    private String firstChar;
}
