package com.nancy.controller;

import com.nancy.dto.TbContentDto;
import com.nancy.pojo.TbContent;
import com.nancy.pojo.TbContentCategory;
import com.nancy.service.IContentService;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ContentController {

    @Autowired
    private IContentService contentService;

    // ========== 内容管理 ==========

    @PostMapping("/content/add")
    public Result addContent(@RequestBody TbContentDto tbContentDto) {
        contentService.addContent(tbContentDto);
        return Result.success();
    }

    @PostMapping("/content/update")
    public Result updateContent(@RequestBody TbContentDto tbContentDto) {
        contentService.updateContent(tbContentDto);
        return Result.success();
    }

    @DeleteMapping("/content/{id}")
    public Result deleteContent(@PathVariable("id") Long id) {
        contentService.deleteContent(id);
        return Result.success();
    }

    @GetMapping("/content/{id}")
    public Result getContent(@PathVariable("id") Long id) {
        TbContent tbContent = contentService.getContent(id);
        return Result.success(tbContent);
    }

    @GetMapping("/content/list/{categoryId}")
    public Result listByCategory(@PathVariable("categoryId") Long categoryId) {
        List<TbContent> list = contentService.listByCategory(categoryId);
        return Result.success(list);
    }

    /**
     * 轮播图内容查询（按分类分组返回）
     * 返回格式: { c1: [...广告列表...], c2: [...], c3: [...] }
     */
    @GetMapping("/content/queryContentMap")
    public Result queryContentMap() {
        Map<String, Object> result = contentService.queryContentMap();
        return Result.success(result);
    }

    // ========== 内容分类管理 ==========

    @GetMapping("/content/category/list")
    public Result listCategories() {
        List<TbContentCategory> list = contentService.listCategories();
        return Result.success(list);
    }

    @PostMapping("/content/category/add")
    public Result addCategory(@RequestBody Map<String, String> params) {
        String name = params.get("name");
        if (name == null || name.isEmpty()) {
            return Result.fail("50000", "分类名称不能为空");
        }
        contentService.addCategory(name);
        return Result.success();
    }

    @DeleteMapping("/content/category/{id}")
    public Result deleteCategory(@PathVariable("id") Long id) {
        contentService.deleteCategory(id);
        return Result.success();
    }
}
