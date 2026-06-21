package com.nancy.controller;

import com.aliyun.oss.OssUtil;
import com.nancy.dto.TbGoodsDto;
import com.nancy.dto.TbSellerDto;
import com.nancy.dto.TbSellerUpdatePwdDto;
import com.nancy.feignclients.ItemCatFeignClient;
import com.nancy.mapper.TbSellerMapper;
import com.nancy.pojo.TbGoods;
import com.nancy.pojo.TbItemCat;
import com.nancy.pojo.TbSeller;
import com.nancy.service.ISellerService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.Result;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbSellerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequestMapping("/seller")
@RestController
public class SellerController {
    @Autowired
    private ISellerService sellerService;

    @Autowired
    private ItemCatFeignClient itemCatFeignClient;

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

    /*
    * 添加商品页面
    * */
    //添加商品
    @PostMapping("/addGoods")
    public Result addGoods(@RequestBody TbGoodsDto tbGoodsDto){
        sellerService.addGoods(tbGoodsDto);
        return Result.success();
    }

    //图片上传
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file){
        String small_pic = ossUtil.upload(file);
        return Result.success(small_pic);
    }

    /*
    * 商品管理页面
    * */
    //分页查询
    @PostMapping("/queryPage")
    public Result queryPage(@RequestBody PageParam<TbGoods> pageParam){
        PageInfo<TbGoods> tbGoodsPageInfo = sellerService.queryPage(pageParam);
        return Result.success(tbGoodsPageInfo);
    }
    //查询全部
    @GetMapping()
    public Result queryAll(){
        List<TbGoods> tbGoods = sellerService.queryAll();
        return Result.success(tbGoods);
    }

    //删除单个商品
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable("id") Long id){
        sellerService.deleteById(id);
        return Result.success();
    }

    //删除多个商品
    @PatchMapping
    public Result batchDelete(@RequestBody List<Long> ids){
        sellerService.batchDelete(ids);
        return Result.success();
    }

    //修改商品（根据id）
    @PostMapping("/updateGoods")
    public Result updateGood(@RequestBody TbGoodsDto tbGoodsDto){
        sellerService.updateGoods(tbGoodsDto);
        return Result.success();
    }

    //查看商品详情
    @GetMapping("/goodsDesc/{id}")
    public Result goodsDesc(@PathVariable("id") Long id){
        TbGoodsDescVo tbGoodsDescVo = sellerService.goodsDesc(id);
        return Result.success(tbGoodsDescVo);
    }

}
