package com.nancy.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbSpecificationOptionVo {
    private Long id;

    private String optionName;

    private Long specId;

    private Integer orders;
}
