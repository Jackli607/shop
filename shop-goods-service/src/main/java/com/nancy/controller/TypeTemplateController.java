package com.nancy.controller;

import com.nancy.dto.TbTypeTemplateDto;
import com.nancy.service.ITypeTemplateService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbTypeTemplateVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "模板管理", description = "商品类型模板增删改查接口")
@RequestMapping("/template")
public class TypeTemplateController {
    @Autowired
    private ITypeTemplateService typeTemplateService;

    @PostMapping
    @Operation(summary = "新增或修改模板")
    public Result save(@RequestBody TbTypeTemplateDto tbTypeTemplateDto){
        typeTemplateService.save(tbTypeTemplateDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "按ID删除模板")
    public Result deleteById(@PathVariable("id") @Parameter(description = "模板ID") Long id){
        typeTemplateService.deleteById(id);
        return Result.success();
    }

    @PatchMapping
    @Operation(summary = "批量删除模板")
    public Result deleteBatch(@RequestBody List<Long> ids){
        typeTemplateService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/queryPage")
    @Operation(summary = "分页查询模板")
    public Result queryPage(@RequestBody PageParam<TbTypeTemplateDto> pageParam){
        PageInfo<TbTypeTemplateVo> pageInfo = typeTemplateService.queryPage(pageParam);
        return Result.success(pageInfo);
    }

    @GetMapping
    @Operation(summary = "查询所有模板")
    public Result queryAll(){
        List<TbTypeTemplateVo> tbTypeTemplateVos = typeTemplateService.queryAll();
        return Result.success(tbTypeTemplateVos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "按ID查询模板")
    public Result queryById(@PathVariable("id") @Parameter(description = "模板ID") Long id){
        TbTypeTemplateVo tbTypeTemplateVo = typeTemplateService.queryById(id);
        return Result.success(tbTypeTemplateVo);
    }
}
