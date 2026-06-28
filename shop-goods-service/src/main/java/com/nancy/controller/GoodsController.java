package com.nancy.controller;

import com.nancy.dto.TbGoodsDto;
import com.nancy.pojo.TbGoods;
import com.nancy.service.IGoodsService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbGoodsVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/seller")
@RestController
public class GoodsController {

    @Autowired
    private IGoodsService goodsService;

    //添加商品
    @PostMapping("/addGoods")
    public Result addGoods(@RequestBody TbGoodsDto tbGoodsDto){
        goodsService.addGoods(tbGoodsDto);
        return Result.success();
    }

    //修改商品
    @PostMapping("/updateGoods")
    public Result updateGoods(@RequestBody TbGoodsDto tbGoodsDto){
        goodsService.updateGoods(tbGoodsDto);
        return Result.success();
    }

    //根据ID查询商品（含描述）
    @GetMapping("/queryById/{id}")
    public Result queryById(@PathVariable("id") Long id){
        TbGoodsVo tbGoodsVo = goodsService.queryById(id);
        return Result.success(tbGoodsVo);
    }

    //查看商品详情（含描述）
    @GetMapping("/goodsDesc/{id}")
    public Result goodsDesc(@PathVariable("id") Long id){
        TbGoodsDescVo tbGoodsDescVo = goodsService.goodsDesc(id);
        return Result.success(tbGoodsDescVo);
    }

    //分页查询
    @PostMapping("/queryPage")
    public Result queryPage(@RequestBody PageParam<TbGoods> pageParam){
        PageInfo<TbGoods> tbGoodsPageInfo = goodsService.queryPage(pageParam);
        return Result.success(tbGoodsPageInfo);
    }

    //查询全部
    @GetMapping()
    public Result queryAll(){
        List<TbGoods> tbGoods = goodsService.queryAll();
        return Result.success(tbGoods);
    }

    //删除单个商品
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable("id") Long id){
        goodsService.deleteById(id);
        return Result.success();
    }

    //批量删除
    @PatchMapping
    public Result batchDelete(@RequestBody List<Long> ids){
        goodsService.batchDelete(ids);
        return Result.success();
    }
}
