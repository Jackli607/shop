package com.nancy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbBrandDto;
import com.nancy.mapper.TbBrandMapper;
import com.nancy.pojo.TbBrand;
import com.nancy.pojo.TbBrandExample;
import com.nancy.service.IBrandService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbBrandVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
public class BrandServiceImpl implements IBrandService {
    @Autowired
    private TbBrandMapper tbBrandMapper;

    @Override
    public void save(TbBrandDto tbBrandDto) {
        TbBrand tbBrand = new TbBrand();
        BeanUtils.copyProperties(tbBrandDto,tbBrand);
        if (tbBrandDto.getId() == null) {
            // id为空，新增
            tbBrandMapper.insertSelective(tbBrand);
        } else {
            // id不为空，编辑修改
            tbBrandMapper.updateByPrimaryKeySelective(tbBrand);
        }
    }

    @Override
    public void delete(Long id) {
        tbBrandMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        //封装查询条件
        TbBrandExample tbBrandExample = new TbBrandExample();
        //andIdIn(ids)==>id in (ids:1,2,3,4)
        tbBrandExample.createCriteria().andIdIn(ids);
        tbBrandMapper.deleteByExample(tbBrandExample);
    }

    @Override
    public TbBrandVo queryById(Long id) {
        TbBrand tbBrand = tbBrandMapper.selectByPrimaryKey(id);
        TbBrandVo tbBrandVo = new TbBrandVo();
        BeanUtils.copyProperties(tbBrand,tbBrandVo);
        return tbBrandVo;
    }

    @Override
    public List<TbBrandVo> queryAll() {
        //通过前端传入的条件进行查询，返回一个List，不给条件则查询所有并返回
        List<TbBrand> tbBrands = tbBrandMapper.selectByExample(null);
        //方法中要求的返回值为List<TbBrandVo>，需要进行类型转换
        //先新建一个数据类型为TbBrandVo的List数组
        List<TbBrandVo> tbBrandVos = new ArrayList<>();
        //使用增强for,遍历tbBrands数组，逐个将其转换成tbBrandVo类型
        for(TbBrand tbBrand : tbBrands){
            TbBrandVo tbBrandVo = new TbBrandVo();
            BeanUtils.copyProperties(tbBrand,tbBrandVo);
            tbBrandVos.add(tbBrandVo);
        }
        return tbBrandVos;
    }

    @Override
    public PageInfo<TbBrandVo> queryPage(PageParam<TbBrandDto> pageParam) {
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        //正常查询，不考虑分页
        TbBrandExample tbBrandExample = new TbBrandExample();

        TbBrandExample.Criteria criteria = tbBrandExample.createCriteria();
        //加条件
        if (StrUtil.isNotBlank(pageParam.getCondition().getName())){
            criteria.andNameLike("%"+pageParam.getCondition().getName()+"%");
        }
        if (StrUtil.isNotBlank(pageParam.getCondition().getFirstChar())){
            criteria.andFirstCharEqualTo(pageParam.getCondition().getFirstChar());
        }

        List<TbBrand> tbBrands = tbBrandMapper.selectByExample(tbBrandExample);
        PageInfo<TbBrandVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());

        //pojo转成vo,返回给前端页面显示
        //先新建一个数据类型为TbBrandVo的List数组
        List<TbBrandVo> tbBrandVos = new ArrayList<>();
        //使用增强for,遍历tbBrands数组，逐个将其转换成tbBrandVo类型
        for(TbBrand tbBrand : tbBrands){
            TbBrandVo tbBrandVo = new TbBrandVo();
            BeanUtils.copyProperties(tbBrand,tbBrandVo);
            tbBrandVos.add(tbBrandVo);
        }
        pageInfo.setRows(tbBrandVos);
        return pageInfo;
    }
}
