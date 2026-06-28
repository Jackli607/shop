package com.nancy.feignclients;

import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "shop-goods-service", path = "/item", contextId = "itemClient", fallbackFactory = com.nancy.fallback.ItemFeignClientFallBack.class)
public interface ItemFeignClient {

    @GetMapping("/{id}")
    Result findById(@PathVariable("id") Long id);
}
