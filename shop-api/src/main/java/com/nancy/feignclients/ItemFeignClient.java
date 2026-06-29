package com.nancy.feignclients;

import com.nancy.dto.ReduceStockDto;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "shop-goods-service", path = "/item", contextId = "itemClient", fallbackFactory = com.nancy.fallback.ItemFeignClientFallBack.class)
public interface ItemFeignClient {

    @GetMapping("/{id}")
    Result findById(@PathVariable("id") Long id);

    @PostMapping("/reduceStock")
    Result reduceStock(@RequestBody List<ReduceStockDto> reduceStockDtos);
}
