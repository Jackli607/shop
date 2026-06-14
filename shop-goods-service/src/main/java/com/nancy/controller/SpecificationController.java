package com.nancy.controller;

import com.nancy.dto.TbSpecificationDto;
import com.nancy.service.ISpecificationService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbSpecificationVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "规格管理", description = "规格及规格选项增删改查接口")
@RequestMapping("/spec")
public class SpecificationController {
    @Autowired
    private ISpecificationService specificationService;

    @PostMapping
    @Operation(summary = "新增或修改规格")
    public Result save(@RequestBody TbSpecificationDto tbSpecificationDto){
        specificationService.save(tbSpecificationDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "按ID删除规格")
    public Result deleteById(@PathVariable("id") @Parameter(description = "规格ID") Long id){
        specificationService.deleteById(id);
        return Result.success();
    }

    @PatchMapping
    @Operation(summary = "批量删除规格")
    public Result deleteBatch(@RequestBody List<Long> ids){
        specificationService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/queryPage")
    @Operation(summary = "分页查询规格")
    public Result queryPage(@RequestBody PageParam<TbSpecificationDto> pageParam){
        PageInfo<TbSpecificationVo> pageInfo = specificationService.queryPage(pageParam);
        return Result.success(pageInfo);
    }

    @GetMapping
    @Operation(summary = "查询所有规格")
    public Result queryAll(){
        List<TbSpecificationVo> tbSpecificationVos = specificationService.queryAll();
        return Result.success(tbSpecificationVos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "按ID查询规格")
    public Result queryById(@PathVariable("id") @Parameter(description = "规格ID") Long id){
        TbSpecificationVo tbSpecificationVo = specificationService.queryById(id);
        return Result.success(tbSpecificationVo);
    }
}
