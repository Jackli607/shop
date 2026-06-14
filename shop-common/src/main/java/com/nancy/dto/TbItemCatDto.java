package com.nancy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbItemCatDto {
    private Long id;

    private Long parentId;

    private String name;

    private Long typeId;

}
