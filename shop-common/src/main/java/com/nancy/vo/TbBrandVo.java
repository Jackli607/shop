package com.nancy.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
/*
* Controller 返回给前端的 JSON 数据，用于前端界面展示
* */
public class TbBrandVo {
    private Long id;

    private String name;

    private String firstChar;
}

