package com.nancy.controller;

import com.nancy.dto.TbSellerDto;
import com.nancy.pojo.TbPlatform;
import com.nancy.service.IPlatformService;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbSellerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/platform")
public class PlatformController {
    @Autowired
    private IPlatformService platformService;

    @GetMapping("/queryById/{id}")
    public Result queryById(@PathVariable("id") Long id){
        TbPlatform tbPlatform = platformService.queryById(id);
        return Result.success(tbPlatform);
    }

    @GetMapping("/queryByUsername/{username}")
    public Result queryByUsername(@PathVariable("username") String username){
        TbPlatform tbPlatform = platformService.queryByUsername(username);
        return Result.success(tbPlatform);
    }


}
