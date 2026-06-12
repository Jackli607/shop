package com.nancy.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbSpecificationVo {
    private Long id;

    private String specName;

    private List<TbSpecificationOptionVo> options;
}
