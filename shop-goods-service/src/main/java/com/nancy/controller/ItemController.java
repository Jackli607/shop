package com.nancy.controller;

import com.nancy.pojo.TbItem;
import com.nancy.mapper.TbItemMapper;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
