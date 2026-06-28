package com.nancy.service;

import com.nancy.dto.TbContentDto;
import com.nancy.pojo.TbContent;
import com.nancy.pojo.TbContentCategory;

import java.util.List;
import java.util.Map;

public interface IContentService {

    // ========== 内容管理 ==========
    void addContent(TbContentDto tbContentDto);
    void updateContent(TbContentDto tbContentDto);
    void deleteContent(Long id);
    TbContent getContent(Long id);
    List<TbContent> listByCategory(Long categoryId);
    Map<String, Object> queryContentMap();

    // ========== 内容分类管理 ==========
    List<TbContentCategory> listCategories();
    void addCategory(String name);
    void deleteCategory(Long id);
}
