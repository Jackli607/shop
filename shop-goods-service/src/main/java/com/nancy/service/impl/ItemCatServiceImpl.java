package com.nancy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbItemCatDto;
import com.nancy.mapper.TbItemCatMapper;
import com.nancy.pojo.TbItemCat;
import com.nancy.pojo.TbItemCatExample;
import com.nancy.service.IItemCatService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbItemCatVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class ItemCatServiceImpl implements IItemCatService {
    @Autowired
    private TbItemCatMapper tbItemCatMapper;

    @Override
    public PageInfo<TbItemCatVo> queryPage(PageParam<TbItemCatDto> pageParam) {
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        TbItemCatExample tbItemCatExample = new TbItemCatExample();
        TbItemCatExample.Criteria criteria = tbItemCatExample.createCriteria();
        if ((pageParam.getCondition() != null && StrUtil.isNotBlank(pageParam.getCondition().getName()))) {
            criteria.andNameLike("%" + pageParam.getCondition().getName() + "%");
        }
        List<TbItemCat> tbItemCats = tbItemCatMapper.selectByExample(tbItemCatExample);
        PageInfo<TbItemCatVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());
        List<TbItemCatVo> tbItemCatVos = BeanUtil.copyToList(tbItemCats, TbItemCatVo.class);
        pageInfo.setRows(tbItemCatVos);
        return pageInfo;
    }

    @Override
    public void save(TbItemCatDto tbItemCatDto) {
        TbItemCat tbItemCat = BeanUtil.copyProperties(tbItemCatDto, TbItemCat.class);
        if (tbItemCatDto.getId() == null) {
            tbItemCatMapper.insertSelective(tbItemCat);
        } else {
            tbItemCatMapper.updateByPrimaryKeySelective(tbItemCat);
        }
    }

    @Override
    public void deleteById(Long id) {
        tbItemCatMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        TbItemCatExample tbItemCatExample = new TbItemCatExample();
        tbItemCatExample.createCriteria().andIdIn(ids);
        tbItemCatMapper.deleteByExample(tbItemCatExample);
    }

    //在全部查询实现树结构查询并返回结果至前端展示
    @Override
    public List<TbItemCatVo> queryAll() {
        //查询出表中所有数据，存入数组中
        List<TbItemCat> tbItemCats = tbItemCatMapper.selectByExample(null);
        //将pojo转为vo
        List<TbItemCatVo> tbItemCatVos = BeanUtil.copyToList(tbItemCats, TbItemCatVo.class);
        //将所有数据对象用map装起来
        HashMap<Long,TbItemCatVo> map = new HashMap<>();
        for (TbItemCatVo tbItemCatVo : tbItemCatVos){
            map.put(tbItemCatVo.getId(),tbItemCatVo);
        }
        //声明一个result数组，装一级父分类
        List<TbItemCatVo> result = new ArrayList<>();
        //遍历tbItemCats全部数据，找出一级父分类
        for (TbItemCatVo tbItemCatVo : tbItemCatVos){
            //初始化children数组，防止报空指针错误
            tbItemCatVo.setChildren(new ArrayList<>());
            //将parentId为0的父类元素添加到result集合中
            if (tbItemCatVo.getParentId() == 0){
                result.add(tbItemCatVo);
            }else {
                //直接通过拿到子元素的parentId找到父类，并将其加入到父类的children集合中
                TbItemCatVo parent = map.get(tbItemCatVo.getParentId());
                //判断父类元素是否真实存在，再进行添加
                if (parent != null) {
                    parent.getChildren().add(tbItemCatVo);
                }
            }
        }
        /*//声明一个result数组，装一级父分类
        //        List<TbItemCatVo> result = new ArrayList<>();
        //        //遍历tbItemCats全部数据，找出一级父分类
        for(TbItemCatVo tbItemCatVo : tbItemCatVos){
            //给每一个tbItemCatVo初始化children数组
            tbItemCatVo.setChildren(new ArrayList<>());
            //如果是一级父分类，parentId为0
            if (tbItemCatVo.getParentId() == 0){
                result.add(tbItemCatVo);
                //System.out.println("result = " + result);
            }else {
                //如果不是就再次遍历全部数据，寻找该分类的父分类，并将其装到父分类的children的集合中
                for (TbItemCatVo tbItemCatVo1 : tbItemCatVos){
                    if (tbItemCatVo1.getParentId() == tbItemCatVo.getId()){
                        tbItemCatVo.getChildren().add(tbItemCatVo1);
                    }
                }
                //System.out.println("tbItemCatVo = " + tbItemCatVo.getChildren());
            }
        }*/
        return result;
    }

    @Override
    public TbItemCatVo queryById(Long id) {
        TbItemCat tbItemCat = tbItemCatMapper.selectByPrimaryKey(id);
        return BeanUtil.copyProperties(tbItemCat, TbItemCatVo.class);
    }
}
