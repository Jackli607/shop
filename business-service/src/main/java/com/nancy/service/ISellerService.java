package com.nancy.service;

import com.nancy.dto.TbSellerDto;
import com.nancy.dto.TbSellerUpdatePwdDto;
import com.nancy.pojo.TbSeller;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbSellerVo;

public interface ISellerService {
    TbSeller queryBySellerId(String sellerId);

    TbSeller getSellerInfo();

    PageInfo<TbSellerVo> querySellerPage(PageParam<TbSellerDto> pageParam);

    void sellerRegister(TbSellerDto tbSellerDto);

    void updateSeller(TbSellerDto tbSellerDto);

    void updateSellerPassword(TbSellerUpdatePwdDto tbSellerUpdatePwdDto);
}
