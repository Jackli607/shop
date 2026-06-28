package com.nancy.controller;

import com.aliyun.oss.OssUtil;
import com.nancy.dto.TbSellerDto;
import com.nancy.dto.TbSellerUpdatePwdDto;
import com.nancy.pojo.TbSeller;
import com.nancy.service.ISellerService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbSellerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequestMapping("/seller")
@RestController
public class SellerController {
    @Autowired
    private ISellerService sellerService;

    @Autowired
    private OssUtil ossUtil;


    @GetMapping("/queryBySellerId/{sellerId}")
    public Result queryBySellerId(@PathVariable("sellerId") String sellerId){
        TbSeller tbSeller = sellerService.queryBySellerId(sellerId);
        return Result.success(tbSeller);
    }

    @GetMapping("/getSellerInfo")
    public Result getSellerInfo(){
        TbSeller sellerInfo = sellerService.getSellerInfo();
        return Result.success(sellerInfo);
    }

    //商家信息分页查询
    //查询所有商家
    @PostMapping("/querySellerPage")
    public Result querySellerPage(@RequestBody PageParam<TbSellerDto> pageParam){
        PageInfo<TbSellerVo> tbSellerVoPageInfo = sellerService.querySellerPage(pageParam);
        return Result.success(tbSellerVoPageInfo);
    }
    //商家注册
    @PostMapping("/sellerRegister")
    public Result sellerRegister(@RequestBody TbSellerDto tbSellerDto){
        sellerService.sellerRegister(tbSellerDto);
        return Result.success();
    }

    //商家信息修改
    @PostMapping("/updateSeller")
    public Result updateSeller(@RequestBody TbSellerDto tbSellerDto){
        sellerService.updateSeller(tbSellerDto);
        return Result.success();
    }

    //商家密码修改
    @PostMapping("/updateSellerPassword")
    public Result updateSellerPassword(@RequestBody TbSellerUpdatePwdDto tbSellerUpdatePwdDto){
        sellerService.updateSellerPassword(tbSellerUpdatePwdDto);
        return Result.success();
    }

    //图片上传
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file){
        String small_pic = ossUtil.upload(file);
        return Result.success(small_pic);
    }

}
