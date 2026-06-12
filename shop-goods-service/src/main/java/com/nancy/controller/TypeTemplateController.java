package com.nancy.controller;

import com.nancy.dto.TbTypeTemplateDto;
import com.nancy.service.ITypeTemplateService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbTypeTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/template")
public class TypeTemplateController {
    @Autowired
    private ITypeTemplateService typeTemplateService;

    @PostMapping
    public Result save(@RequestBody TbTypeTemplateDto tbTypeTemplateDto){
        typeTemplateService.save(tbTypeTemplateDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable("id")Long id){
        typeTemplateService.deleteById(id);
        return Result.success();
    }

    @PatchMapping
    public Result deleteBatch(@RequestBody List<Long> ids){
        typeTemplateService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/queryPage")
    public Result queryPage(@RequestBody PageParam<TbTypeTemplateDto> pageParam){
        PageInfo<TbTypeTemplateVo> pageInfo = typeTemplateService.queryPage(pageParam);
        return Result.success(pageInfo);
    }

    @GetMapping
    public Result queryAll(){
        List<TbTypeTemplateVo> tbTypeTemplateVos = typeTemplateService.queryAll();
        return Result.success(tbTypeTemplateVos);
    }

    @GetMapping("/{id}")
    public Result queryById(@PathVariable("id") Long id){
        TbTypeTemplateVo tbTypeTemplateVo = typeTemplateService.queryById(id);
        return Result.success(tbTypeTemplateVo);
    }
}
