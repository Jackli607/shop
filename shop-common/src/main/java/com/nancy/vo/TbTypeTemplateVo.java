package com.nancy.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbTypeTemplateVo {
    private Long id;

    private String name;

    private String specIds;

    private String brandIds;

    private String customAttributeItems;
}
