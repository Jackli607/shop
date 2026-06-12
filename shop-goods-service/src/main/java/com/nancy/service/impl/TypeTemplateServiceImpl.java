package com.nancy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbTypeTemplateDto;
import com.nancy.mapper.TbTypeTemplateMapper;
import com.nancy.pojo.TbTypeTemplate;
import com.nancy.pojo.TbTypeTemplateExample;
import com.nancy.service.ITypeTemplateService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbTypeTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class TypeTemplateServiceImpl implements ITypeTemplateService {
    @Autowired
    private TbTypeTemplateMapper tbTypeTemplateMapper;
    @Override
    public PageInfo<TbTypeTemplateVo> queryPage(PageParam<TbTypeTemplateDto> pageParam) {
        //开启分页查询，pagehelper会自动查询数据库并封装成page对象
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        //创建查询条件示例对象，用于后续动态拼接SQL查询条件
        TbTypeTemplateExample tbTypeTemplateExample = new TbTypeTemplateExample();
        //创建查询条件构造器
        TbTypeTemplateExample.Criteria criteria = tbTypeTemplateExample.createCriteria();
        //动态添加条件（判断空值）
        if ((pageParam.getCondition() != null && StrUtil.isNotBlank(pageParam.getCondition().getName()))){
            criteria.andNameLike("%"+pageParam.getCondition().getName()+"%");
        }
        //执行查询条件
        List<TbTypeTemplate> tbTypeTemplates = tbTypeTemplateMapper.selectByExample(tbTypeTemplateExample);
        //初始化分页查询结果封装对象，用于返回前端
        PageInfo<TbTypeTemplateVo> pageInfo = new PageInfo<>();
        //从pagehelper查询封装的page对象中获取数据总条数并赋值给pageinfo传给前端
        pageInfo.setTotal(page.getTotal());
        //将pojo转换为vo
        List<TbTypeTemplateVo> tbTypeTemplateVos = BeanUtil.copyToList(tbTypeTemplates, TbTypeTemplateVo.class);
        pageInfo.setRows(tbTypeTemplateVos);
        return pageInfo;
    }

    @Override
    public void save(TbTypeTemplateDto tbTypeTemplateDto) {
        //将前端传过来的dto转为pojo
        TbTypeTemplate tbTypeTemplate = new TbTypeTemplate();
        BeanUtil.copyProperties(tbTypeTemplateDto,tbTypeTemplate,false);
        if (tbTypeTemplateDto.getId()==null){
            tbTypeTemplateMapper.insert(tbTypeTemplate);
        }else {
            tbTypeTemplateMapper.updateByPrimaryKey(tbTypeTemplate);
        }
    }

    @Override
    public void deleteById(Long id) {
        tbTypeTemplateMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        TbTypeTemplateExample tbTypeTemplateExample = new TbTypeTemplateExample();
        tbTypeTemplateExample.createCriteria().andIdIn(ids);
        tbTypeTemplateMapper.deleteByExample(tbTypeTemplateExample);
    }

    @Override
    public List<TbTypeTemplateVo> queryAll() {
        List<TbTypeTemplate> tbTypeTemplates = tbTypeTemplateMapper.selectByExample(null);
        List<TbTypeTemplateVo> tbTypeTemplateVos = BeanUtil.copyToList(tbTypeTemplates, TbTypeTemplateVo.class);
        return tbTypeTemplateVos;
    }

    @Override
    public TbTypeTemplateVo queryById(Long id) {
        TbTypeTemplate tbTypeTemplate = tbTypeTemplateMapper.selectByPrimaryKey(id);
        TbTypeTemplateVo tbTypeTemplateVo = new TbTypeTemplateVo();
        BeanUtil.copyProperties(tbTypeTemplate,tbTypeTemplateVo,false);
        return tbTypeTemplateVo;

    }


}
