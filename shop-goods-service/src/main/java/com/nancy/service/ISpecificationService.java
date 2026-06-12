package com.nancy.service;

import com.nancy.dto.TbSpecificationDto;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbSpecificationVo;

import java.util.List;

public interface ISpecificationService {
    //添加/修改规格选项
    void save(TbSpecificationDto tbSpecificationDto);
    //删除规格选项
    void deleteById(Long id);
    //批量删除规格选项
    void deleteBatch(List<Long> ids);
    //根据id查询规格
    TbSpecificationVo queryById(Long id);
    //查询全部规格选项
    List<TbSpecificationVo> queryAll();
    //分页查询
    PageInfo<TbSpecificationVo> queryPage(PageParam<TbSpecificationDto> pageParam);
}
