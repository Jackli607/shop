package com.nancy.service.impl;

import com.nancy.dto.TbContentDto;
import com.nancy.mapper.TbContentCategoryMapper;
import com.nancy.mapper.TbContentMapper;
import com.nancy.pojo.TbContent;
import com.nancy.pojo.TbContentCategory;
import com.nancy.pojo.TbContentCategoryExample;
import com.nancy.pojo.TbContentExample;
import com.nancy.service.IContentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ContentServiceImpl implements IContentService {

    @Autowired
    private TbContentMapper tbContentMapper;

    @Autowired
    private TbContentCategoryMapper tbContentCategoryMapper;

    // ========== 内容管理 ==========

    @Override
    public void addContent(TbContentDto tbContentDto) {
        TbContent tbContent = new TbContent();
        BeanUtils.copyProperties(tbContentDto, tbContent);
        tbContentMapper.insertSelective(tbContent);
    }

    @Override
    public void updateContent(TbContentDto tbContentDto) {
        TbContent tbContent = new TbContent();
        BeanUtils.copyProperties(tbContentDto, tbContent);
        tbContentMapper.updateByPrimaryKeySelective(tbContent);
    }

    @Override
    public void deleteContent(Long id) {
        tbContentMapper.deleteByPrimaryKey(id);
    }

    @Override
    public TbContent getContent(Long id) {
        return tbContentMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<TbContent> listByCategory(Long categoryId) {
        TbContentExample example = new TbContentExample();
        example.createCriteria().andCategoryIdEqualTo(categoryId);
        example.setOrderByClause("sort_order asc");
        return tbContentMapper.selectByExample(example);
    }

    // ========== 内容分类管理 ==========

    @Override
    public List<TbContentCategory> listCategories() {
        return tbContentCategoryMapper.selectByExample(null);
    }

    @Override
    public void addCategory(String name) {
        TbContentCategory category = new TbContentCategory();
        category.setName(name);
        tbContentCategoryMapper.insertSelective(category);
    }

    @Override
    public void deleteCategory(Long id) {
        tbContentCategoryMapper.deleteByPrimaryKey(id);
    }

    @Override
    public Map<String, Object> queryContentMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        List<TbContentCategory> categories = tbContentCategoryMapper.selectByExample(null);
        int index = 1;
        for (TbContentCategory category : categories) {
            TbContentExample example = new TbContentExample();
            example.createCriteria().andCategoryIdEqualTo(category.getId());
            example.setOrderByClause("sort_order asc");
            List<TbContent> contents = tbContentMapper.selectByExample(example);
            map.put("c" + index, contents);
            index++;
        }
        return map;
    }
}
