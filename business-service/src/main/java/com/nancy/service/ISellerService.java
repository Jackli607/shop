package com.nancy.service;

import com.nancy.dto.TbGoodsDto;
import com.nancy.dto.TbSellerDto;
import com.nancy.dto.TbSellerUpdatePwdDto;
import com.nancy.pojo.TbGoods;
import com.nancy.pojo.TbItemCat;
import com.nancy.pojo.TbSeller;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbSellerVo;

import java.util.List;

public interface ISellerService {
    TbSeller queryBySellerId(String sellerId);

    TbSeller getSellerInfo();

    PageInfo<TbSellerVo> querySellerPage(PageParam<TbSellerDto> pageParam);

    void sellerRegister(TbSellerDto tbSellerDto);

    void updateSeller(TbSellerDto tbSellerDto);

    void updateSellerPassword(TbSellerUpdatePwdDto tbSellerUpdatePwdDto);

    void updateGoods(TbGoodsDto tbGoodsDto);

    void addGoods(TbGoodsDto  tbGoodsDto);

    TbGoodsDescVo goodsDesc(Long id);

    PageInfo<TbGoods> queryPage(PageParam<TbGoods> pageParam);

    List<TbGoods> queryAll();

    void deleteById(Long id);

    void batchDelete(List<Long> ids);
}
