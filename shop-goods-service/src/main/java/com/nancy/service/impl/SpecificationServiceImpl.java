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
    /**
     * 保存规格信息（新增或修改）
     * <p>
     * 新增操作：
     * 1. 将前端传入的DTO转换为POJO并插入规格表
     * 2. 将规格选项列表逐条插入选项表，并关联规格表的自增主键ID
     * <p>
     * 修改操作：
     * 1. 根据ID更新规格表信息
     * 2. 先删除该规格下所有旧的规格选项
     * 3. 再将前端传入的新规格选项列表逐条插入选项表
     *
     * @param tbSpecificationDto 规格信息DTO，包含规格基本信息及规格选项列表
     */
    public void save(TbSpecificationDto tbSpecificationDto) {
        // 将前端传入的规格DTO对象转换为规格POJO对象，便于持久层操作
        TbSpecification tbSpecification = new TbSpecification();
        BeanUtils.copyProperties(tbSpecificationDto, tbSpecification);

        // 根据ID判断当前操作是新增还是修改（ID为空则为新增，否则为修改）
        if (tbSpecificationDto.getId() == null) {
            // ==================== 新增操作 ====================
            // 执行规格表插入，insertSelective会自动生成并回填自增主键ID到tbSpecification对象中
            tbSpecificationMapper.insertSelective(tbSpecification);

            // 判断规格选项列表是否为空，若不为空则逐条插入选项表
            if (tbSpecificationDto.getOptions() != null) {
                // 遍历前端传入的规格选项DTO列表
                for (TbSpecificationOptionDto optionDto : tbSpecificationDto.getOptions()) {
                    // 将选项DTO转换为选项POJO
                    TbSpecificationOption option = new TbSpecificationOption();
                    BeanUtils.copyProperties(optionDto, option);
                    // 将刚刚插入规格表后生成的自增主键ID，设置到选项对象中作为外键关联
                    option.setSpecId(tbSpecification.getId());
                    // 执行选项表插入，完成规格与选项的级联保存
                    optionMapper.insert(option);
                }
            }
        } else {
            // ==================== 修改操作 ====================
            // 根据ID更新规格表中的基本信息（如规格名称等）
            tbSpecificationMapper.updateByPrimaryKey(tbSpecification);

            // 1. 先删除该规格下所有旧的规格选项（采用全量更新策略：先删后插，简单且数据一致性高）
            TbSpecificationOptionExample example = new TbSpecificationOptionExample();
            // 构建查询条件：spec_id等于当前规格的ID
            example.createCriteria().andSpecIdEqualTo(tbSpecificationDto.getId());
            // 执行批量删除，清除该规格下所有关联的旧选项
            optionMapper.deleteByExample(example);

            // 2. 再插入前端传入的最新规格选项列表
            if (tbSpecificationDto.getOptions() != null) {
                // 遍历新的规格选项列表
                for (TbSpecificationOptionDto optionDto : tbSpecificationDto.getOptions()) {
                    // 将选项DTO转换为选项POJO
                    TbSpecificationOption option = new TbSpecificationOption();
                    BeanUtils.copyProperties(optionDto, option);
                    // 设置外键关联（使用当前规格ID，确保选项与规格正确关联）
                    option.setSpecId(tbSpecificationDto.getId());
                    // 执行选项表插入，重新建立该规格的选项数据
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
        BeanUtil.copyProperties(tbSpecification, tbSpecificationVo, false);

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
