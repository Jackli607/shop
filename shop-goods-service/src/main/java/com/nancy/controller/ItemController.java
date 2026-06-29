package com.nancy.controller;

import com.nancy.dto.ReduceStockDto;
import com.nancy.pojo.TbItem;
import com.nancy.mapper.TbItemMapper;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/item")
@RestController
public class ItemController {

    @Autowired
    private TbItemMapper tbItemMapper;

    @GetMapping("/{id}")
    public Result findById(@PathVariable("id") Long id) {
        TbItem tbItem = tbItemMapper.selectByPrimaryKey(id);
        return Result.success(tbItem);
    }

    @PostMapping("/reduceStock")
    public Result reduceStock(@RequestBody List<ReduceStockDto> reduceStockDtos) {
        for (ReduceStockDto dto : reduceStockDtos) {
            TbItem item = tbItemMapper.selectByPrimaryKey(dto.getId());
            if (item != null) {
                item.setNum(item.getNum() - dto.getNum());
                tbItemMapper.updateByPrimaryKeySelective(item);
            }
        }
        return Result.success();
    }
}
