package com.nancy.controller;

import com.nancy.dto.TbItemCatDto;
import com.nancy.service.IItemCatService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbItemCatVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "分类管理", description = "商品分类增删改查接口")
@RequestMapping("/itemcat")
public class ItemCatController {
    @Autowired
    private IItemCatService itemCatService;

    @PostMapping("/queryPage")
    @Operation(summary = "分页查询分类")
    public Result queryPage(@RequestBody PageParam<TbItemCatDto> pageParam) {
        PageInfo<TbItemCatVo> pageInfo = itemCatService.queryPage(pageParam);
        return Result.success(pageInfo);
    }

    @PostMapping("/save")
    @Operation(summary = "新增或修改分类")
    public Result save(@RequestBody TbItemCatDto tbItemCatDto) {
        itemCatService.save(tbItemCatDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "按ID删除分类")
    public Result deleteById(@PathVariable("id") @Parameter(description = "分类ID") Long id) {
        itemCatService.deleteById(id);
        return Result.success();
    }

    @PatchMapping
    @Operation(summary = "批量删除分类")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        itemCatService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "按ID查询分类")
    public Result queryById(@PathVariable("id") @Parameter(description = "分类ID") Long id) {
        TbItemCatVo vo = itemCatService.queryById(id);
        return Result.success(vo);
    }

    @GetMapping
    @Operation(summary = "查询所有分类")
    public Result queryAll() {
        List<TbItemCatVo> list = itemCatService.queryAll();
        return Result.success(list);
    }
}
