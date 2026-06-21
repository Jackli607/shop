package com.nancy.service;

import com.nancy.dto.TbSellerDto;
import com.nancy.pojo.TbPlatform;
import com.nancy.util.PageParam;
import com.nancy.vo.TbSellerVo;

public interface IPlatformService {
    TbPlatform queryById(Long id);

    TbPlatform queryByUsername(String username);

}
