package com.nancy.controller;

import com.nancy.dto.TbUserDto;
import com.nancy.pojo.TbUser;
import com.nancy.service.IUserService;
import com.nancy.util.PasswordUtil;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/user/register")
    public Result register(@RequestBody TbUserDto tbUserDto) {
        // 密码加密：生成随机 salt，MD5×7 加密
        String salt = PasswordUtil.generateSalt();
        String encryptedPwd = PasswordUtil.encryptPassword(tbUserDto.getPassword(), salt);
        tbUserDto.setSalt(salt);
        tbUserDto.setPassword(encryptedPwd);
        userService.register(tbUserDto);
        return Result.success();
    }

    /**
     * 按用户名查询用户
     */
    @GetMapping("/user/queryByUsername/{username}")
    public Result queryByUsername(@PathVariable("username") String username){
        TbUser tbUser = userService.queryByUsername(username);
        return Result.success(tbUser);
    }
}
