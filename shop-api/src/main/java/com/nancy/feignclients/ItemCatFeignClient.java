package com.nancy.feignclients;


import com.nancy.util.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;


@FeignClient(value = "shop-goods-service", contextId = "itemCatClient", path = "/itemcat")  // 服务名，与 Nacos 注册名称一致
public interface ItemCatFeignClient {

    @GetMapping
    Result queryAll();
}