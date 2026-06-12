package com.nancy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbSpecificationDto {
    private Long id;

    private String specName;

    private List<TbSpecificationOptionDto> options;
}
