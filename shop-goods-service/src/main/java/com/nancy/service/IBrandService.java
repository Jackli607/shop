package com.nancy.service;

import com.nancy.dto.TbBrandDto;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbBrandVo;

import java.util.List;

public interface IBrandService {
    void save(TbBrandDto tbBrandDto);

    void delete(Long id);

    void deleteBatch(List<Long> ids);

    TbBrandVo queryById(Long id);

    List<TbBrandVo> queryAll();

    //接收前端传过来的数据dto，进行查询，将查询到的数据vo返回值前端展示
    PageInfo<TbBrandVo> queryPage(PageParam<TbBrandDto> pageParam);
}
