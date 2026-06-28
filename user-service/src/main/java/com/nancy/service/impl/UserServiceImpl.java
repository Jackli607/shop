package com.nancy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.nancy.dto.TbUserDto;
import com.nancy.mapper.TbUserMapper;
import com.nancy.pojo.TbUser;
import com.nancy.pojo.TbUserExample;
import com.nancy.service.IUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private TbUserMapper tbUserMapper;

    @Override
    public void register(TbUserDto tbUserDto) {
        //dto转pojo
        TbUser tbUser = new TbUser();
        BeanUtils.copyProperties(tbUserDto,tbUser);
        tbUserMapper.insert(tbUser);
    }

    @Override
    public TbUser queryByUsername(String username) {
        TbUserExample example = new TbUserExample();
        example.createCriteria().andUsernameEqualTo(username);
        List<TbUser> tbUsers = tbUserMapper.selectByExample(example);
        return tbUsers.isEmpty() ? null : tbUsers.get(0);
    }
}
