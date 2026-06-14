package com.nancy.service;

import com.nancy.dto.TbItemCatDto;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbItemCatVo;

import java.util.List;

public interface IItemCatService {
    //分页查询
    PageInfo<TbItemCatVo> queryPage(PageParam<TbItemCatDto> pageParam);

    //新建/修改分类
    void save(TbItemCatDto tbItemCatDto);

    //删除分类
    void deleteById(Long id);

    //批量删除
    void deleteBatch(List<Long> ids);

    //查询所有分类
    List<TbItemCatVo> queryAll();

    //根据id查询分类
    TbItemCatVo queryById(Long id);
}
