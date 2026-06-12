package com.nancy.service;

import com.nancy.dto.TbTypeTemplateDto;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbTypeTemplateVo;

import java.util.List;

public interface ITypeTemplateService {
    //分页查询
    public PageInfo<TbTypeTemplateVo> queryPage(PageParam<TbTypeTemplateDto> pageParam);

    //新建/修改模板
    void save(TbTypeTemplateDto tbTypeTemplateDto);

    //根据id删除模板
    void deleteById(Long id);

    //批量删除
    void deleteBatch(List<Long> ids);

    //查询所有模板
    List<TbTypeTemplateVo> queryAll();

    //根据id查询模板
    TbTypeTemplateVo queryById(Long id);

}
