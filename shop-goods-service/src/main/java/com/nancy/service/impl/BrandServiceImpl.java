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
        // 使用PageHelper开启分页功能，传入当前页码和每页显示条数。
        // 它基于MyBatis拦截器机制，会自动拦截紧随其后的第一条查询SQL，并追加分页语句（如LIMIT），
        // 同时将查询到的总记录数等信息封装在返回的Page对象中，因此后续的查询代码按正常逻辑编写即可，无需手动处理分页。
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        // 创建品牌查询条件对象
        TbBrandExample tbBrandExample = new TbBrandExample();

        // 创建查询条件构建器
        TbBrandExample.Criteria criteria = tbBrandExample.createCriteria();
        
        // 动态添加查询条件
        // 如果品牌名称不为空，添加名称模糊查询
        if (StrUtil.isNotBlank(pageParam.getCondition().getName())){
            criteria.andNameLike("%" + pageParam.getCondition().getName() + "%");
        }
        // 如果品牌首字母不为空，添加首字母精确匹配查询
        if (StrUtil.isNotBlank(pageParam.getCondition().getFirstChar())){
            criteria.andFirstCharEqualTo(pageParam.getCondition().getFirstChar());
        }

        // 执行查询，获取品牌POJO列表（PageHelper已自动拦截并处理分页逻辑）
        List<TbBrand> tbBrands = tbBrandMapper.selectByExample(tbBrandExample);
        
        // 初始化分页结果封装对象，并从Page对象中获取总记录数
        PageInfo<TbBrandVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());

        // 将POJO列表转换为VO列表，以便返回给前端页面展示
        List<TbBrandVo> tbBrandVos = new ArrayList<>();
        // 遍历POJO列表，逐个转换为VO对象
        for(TbBrand tbBrand : tbBrands){
            TbBrandVo tbBrandVo = new TbBrandVo();
            // 使用BeanUtils将POJO的属性拷贝到VO中
            BeanUtils.copyProperties(tbBrand, tbBrandVo);
            tbBrandVos.add(tbBrandVo);
        }
        
        // 将转换后的VO数据行设置到分页结果对象中并返回
        pageInfo.setRows(tbBrandVos);
        return pageInfo;
    }
}
