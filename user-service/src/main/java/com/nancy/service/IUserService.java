package com.nancy.service;

import com.nancy.dto.TbUserDto;
import com.nancy.pojo.TbUser;

public interface IUserService {
    void register(TbUserDto tbUserDto);

    TbUser queryByUsername(String username);
}
