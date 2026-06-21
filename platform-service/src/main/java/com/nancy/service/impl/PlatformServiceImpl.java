package com.nancy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbSellerDto;
import com.nancy.mapper.TbPlatformMapper;
import com.nancy.pojo.TbPlatform;
import com.nancy.pojo.TbPlatformExample;
import com.nancy.pojo.TbSellerExample;
import com.nancy.service.IPlatformService;
import com.nancy.util.PageParam;
import com.nancy.vo.TbSellerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlatformServiceImpl implements IPlatformService {
    @Autowired
    private TbPlatformMapper tbPlatformMapper;


    @Override
    public TbPlatform queryById(Long id) {
        return tbPlatformMapper.selectByPrimaryKey(id);
    }

    @Override
    public TbPlatform queryByUsername(String username) {
        TbPlatformExample example = new TbPlatformExample();
        example.createCriteria().andUsernameEqualTo(username);
        List<TbPlatform> list = tbPlatformMapper.selectByExample(example);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }


}
