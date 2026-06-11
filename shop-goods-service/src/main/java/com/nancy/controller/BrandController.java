package com.nancy.controller;

import com.nancy.dto.TbBrandDto;
import com.nancy.service.IBrandService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbBrandVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/brand")
public class BrandController {
    @Autowired
    private IBrandService brandService;

    @PostMapping("/save")
    public Result save(@RequestBody TbBrandDto tbBrandDto){
        brandService.save(tbBrandDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable("id") Long id){
        brandService.delete(id);
        return Result.success();
    }

    @PatchMapping
    public Result deleteByIds(@RequestBody List<Long> ids){
        brandService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result queryById(@PathVariable("id") Long id){
        TbBrandVo tbBrandVo = brandService.queryById(id);
        return Result.success(tbBrandVo);
    }

    @GetMapping
    public Result queryAll(){
        List<TbBrandVo> tbBrandVos = brandService.queryAll();
        return Result.success(tbBrandVos);
    }

    @PostMapping("/querypage")
    public Result queryPage(@RequestBody PageParam<TbBrandDto> pageParam){
        PageInfo<TbBrandVo> tbBrandVoPageInfo = brandService.queryPage(pageParam);
        return Result.success(tbBrandVoPageInfo);
    }
}
