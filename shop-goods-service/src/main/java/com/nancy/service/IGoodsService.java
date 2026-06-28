package com.nancy.service;

import com.nancy.dto.TbGoodsDto;
import com.nancy.pojo.TbGoods;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbGoodsVo;

import java.util.List;

public interface IGoodsService {
    void addGoods(TbGoodsDto tbGoodsDto);

    void updateGoods(TbGoodsDto tbGoodsDto);

    TbGoodsVo queryById(Long id);

    TbGoodsDescVo goodsDesc(Long id);

    PageInfo<TbGoods> queryPage(PageParam<TbGoods> pageParam);

    List<TbGoods> queryAll();

    void deleteById(Long id);

    void batchDelete(List<Long> ids);
}
