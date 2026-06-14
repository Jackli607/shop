package com.nancy.vo;

import com.nancy.dto.TbItemCatDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbItemCatVo {
    private Long id;

    private Long parentId;

    private String name;

    private Long typeId;

    private String parentPath;

    private List<TbItemCatVo> children;
}
