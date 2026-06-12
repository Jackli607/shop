package com.nancy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbSpecificationOptionDto;
import com.nancy.dto.TbSpecificationDto;
import com.nancy.mapper.TbSpecificationMapper;
import com.nancy.mapper.TbSpecificationOptionMapper;
import com.nancy.pojo.TbSpecification;
import com.nancy.pojo.TbSpecificationOption;
import com.nancy.pojo.TbSpecificationExample;
import com.nancy.pojo.TbSpecificationOptionExample;
import com.nancy.service.ISpecificationService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbSpecificationOptionVo;
import com.nancy.vo.TbSpecificationVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpecificationServiceImpl implements ISpecificationService {
    @Autowired
    private TbSpecificationMapper tbSpecificationMapper;
    @Autowired
    private TbSpecificationOptionMapper optionMapper;

    @Override
    @Transactional
    public void save(TbSpecificationDto tbSpecificationDto) {
        //将前端传过来的dto转为pojo
        TbSpecification tbSpecification = new TbSpecification();
        BeanUtils.copyProperties(tbSpecificationDto, tbSpecification);
        if (tbSpecificationDto.getId() == null) {
            //新增spec
            tbSpecificationMapper.insertSelective(tbSpecification);
            //新增option，将spec的自增id设置给每个option
            if (tbSpecificationDto.getOptions() != null) {
                for (TbSpecificationOptionDto optionDto : tbSpecificationDto.getOptions()) {
                    TbSpecificationOption option = new TbSpecificationOption();
                    BeanUtils.copyProperties(optionDto, option);
                    option.setSpecId(tbSpecification.getId());
                    optionMapper.insert(option);
                }
            }
        } else {
            //修改spec
            tbSpecificationMapper.updateByPrimaryKey(tbSpecification);
            //先删除旧的option
            TbSpecificationOptionExample example = new TbSpecificationOptionExample();
            example.createCriteria().andSpecIdEqualTo(tbSpecificationDto.getId());
            optionMapper.deleteByExample(example);
            //再插入新的option
            if (tbSpecificationDto.getOptions() != null) {
                for (TbSpecificationOptionDto optionDto : tbSpecificationDto.getOptions()) {
                    TbSpecificationOption option = new TbSpecificationOption();
                    BeanUtils.copyProperties(optionDto, option);
                    option.setSpecId(tbSpecificationDto.getId());
                    optionMapper.insert(option);
                }
            }
        }
    }

    /*
     * 删除一行
     * 先删除option
     * 再删除spec
     * （因为option表通过外键与spec关联，数据显示在spec数据的下拉框中）
     * */
    @Override
    @Transactional
    public void deleteById(Long specId) {
        //删除option
        TbSpecificationOptionExample tbSpecificationOptionExample = new TbSpecificationOptionExample();
        tbSpecificationOptionExample.createCriteria().andSpecIdEqualTo(specId);
        optionMapper.deleteByExample(tbSpecificationOptionExample);
        //再删除spec
        tbSpecificationMapper.deleteByPrimaryKey(specId);
    }

    //级联删除，和单独删除一条spec数据一样，先删除与spec关联的option，再删除spec
    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //删除option中的数据（按spec_id删除，ids是spec的id）
        TbSpecificationOptionExample tbSpecificationOptionExample = new TbSpecificationOptionExample();
        tbSpecificationOptionExample.createCriteria().andSpecIdIn(ids);
        optionMapper.deleteByExample(tbSpecificationOptionExample);
        //再删除spec中的数据
        TbSpecificationExample tbSpecificationExample = new TbSpecificationExample();
        tbSpecificationExample.createCriteria().andIdIn(ids);
        tbSpecificationMapper.deleteByExample(tbSpecificationExample);
    }

    @Override
    public TbSpecificationVo queryById(Long id) {
        // 根据主键ID查询规格信息（POJO）
        TbSpecification tbSpecification = tbSpecificationMapper.selectByPrimaryKey(id);
        // 创建规格VO对象，用于封装返回给前端的数据
        TbSpecificationVo tbSpecificationVo = new TbSpecificationVo();
        // 将规格POJO的属性拷贝到VO对象中
        BeanUtil.copyProperties(tbSpecification,tbSpecificationVo, false );

        //查询关联的规格选项
        TbSpecificationOptionExample optionExample = new TbSpecificationOptionExample();
        // 设置查询条件：规格选项的specId等于当前规格的id
        optionExample.createCriteria().andSpecIdEqualTo(id);
        // 执行查询，获取关联的规格选项列表（POJO）
        List<TbSpecificationOption> options = optionMapper.selectByExample(optionExample);
        // 将规格选项POJO列表批量转换为VO列表
        List<TbSpecificationOptionVo> optionVos = BeanUtil.copyToList(options, TbSpecificationOptionVo.class);
        // 将转换后的规格选项VO列表设置到规格VO对象中
        tbSpecificationVo.setOptions(optionVos);

        // 返回包含规格基本信息及其关联选项的完整VO对象
        return tbSpecificationVo;
    }

    @Override
    public List<TbSpecificationVo> queryAll() {
        //通过前端传回来的数据进行查询，传的是null则查询全部
        List<TbSpecification> tbSpecifications = tbSpecificationMapper.selectByExample(null);
        //方法中要求的返回值为List<TbSpecificationVo>，需进行类型转换 pojo转vo
        //使用hutool的StreamUtil工具类进行转换
        return BeanUtil.copyToList(tbSpecifications, TbSpecificationVo.class);
    }

    @Override
    public PageInfo<TbSpecificationVo> queryPage(PageParam<TbSpecificationDto> pageParam) {
        //开启分页查询
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        // 创建规格查询条件示例对象，用于后续动态拼接SQL查询条件（如规格名称模糊查询）
        TbSpecificationExample tbSpecificationExample = new TbSpecificationExample();
        //创建查询条件构建器
        TbSpecificationExample.Criteria criteria = tbSpecificationExample.createCriteria();
        //动态添加条件
        if ((pageParam.getCondition() != null && StrUtil.isNotBlank(pageParam.getCondition().getSpecName()))) {
            criteria.andSpecNameLike("%" + pageParam.getCondition().getSpecName() + "%");
        }
        //执行查询
        List<TbSpecification> tbSpecifications = tbSpecificationMapper.selectByExample(tbSpecificationExample);
        //初始化分页结果封装对象，并从Page对象中获取总记录数
        PageInfo<TbSpecificationVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());
        //将POJO列表转换为VO列表，以便返回给前端页面展示
        List<TbSpecificationVo> tbSpecificationVos = BeanUtil.copyToList(tbSpecifications, TbSpecificationVo.class);
        //将转换后的vo数据行设置到分页结果对象中并返回
        pageInfo.setRows(tbSpecificationVos);
        return pageInfo;
    }
}
