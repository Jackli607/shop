package com.nancy.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbSpecificationOptionDto {
    private Long id;

    private String optionName;

    private Long specId;

    private Integer orders;
}
