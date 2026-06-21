package com.nancy.controller;

import com.nancy.dto.TbBrandDto;
import com.nancy.service.IBrandService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbBrandVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "品牌管理", description = "品牌增删改查接口")
@RequestMapping("/brand")
public class BrandController {
    @Autowired
    private IBrandService brandService;

    @PostMapping
    @Operation(summary = "新增或修改品牌")
    public Result save(@RequestBody TbBrandDto tbBrandDto){
        brandService.save(tbBrandDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "按ID删除品牌")
    public Result deleteById(@PathVariable("id") @Parameter(description = "品牌ID") Long id){
        brandService.delete(id);
        return Result.success();
    }

    @PatchMapping
    @Operation(summary = "批量删除品牌")
    public Result deleteByIds(@RequestBody List<Long> ids){
        brandService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "按ID查询品牌")
    public Result queryById(@PathVariable("id") @Parameter(description = "品牌ID") Long id){
        TbBrandVo tbBrandVo = brandService.queryById(id);
        return Result.success(tbBrandVo);
    }

    @GetMapping
    @Operation(summary = "查询所有品牌")
    public Result queryAll(){
        Object principal = SecurityUtils.getSubject().getPrincipal();
        System.out.println("principal = " + principal);
        List<TbBrandVo> tbBrandVos = brandService.queryAll();
        return Result.success(tbBrandVos);
    }

    @PostMapping("/querypage")
    @Operation(summary = "分页查询品牌")
    public Result queryPage(@RequestBody PageParam<TbBrandDto> pageParam){
        PageInfo<TbBrandVo> tbBrandVoPageInfo = brandService.queryPage(pageParam);
        return Result.success(tbBrandVoPageInfo);
    }
}
