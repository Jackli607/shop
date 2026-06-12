package com.nancy.controller;

import com.nancy.dto.TbSpecificationDto;
import com.nancy.service.ISpecificationService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbSpecificationVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/spec")
public class SpecificationController {
    @Autowired
    private ISpecificationService specificationService;

    @PostMapping
    public Result save(@RequestBody TbSpecificationDto tbSpecificationDto){
        specificationService.save(tbSpecificationDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable("id") Long id){
        specificationService.deleteById(id);
        return Result.success();
    }

    @PatchMapping
    public Result deleteBatch(@RequestBody List<Long> ids){
        specificationService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/queryPage")
    public Result queryPage(@RequestBody PageParam<TbSpecificationDto> pageParam){
        PageInfo<TbSpecificationVo> pageInfo = specificationService.queryPage(pageParam);
        return Result.success(pageInfo);
    }

    @GetMapping
    public Result queryAll(){
        List<TbSpecificationVo> tbSpecificationVos = specificationService.queryAll();
        return Result.success(tbSpecificationVos);
    }

    @GetMapping("/{id}")
    public Result queryById(@PathVariable("id")Long id){
        TbSpecificationVo tbSpecificationVo = specificationService.queryById(id);
        return Result.success(tbSpecificationVo);
    }
}
