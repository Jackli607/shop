package com.nancy.feignclients;

import com.nancy.fallback.SellerFeignClientFallBack;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(value = "business-service",path = "/seller",fallbackFactory = SellerFeignClientFallBack.class)
public interface SellerFeignClient {
    @GetMapping("/queryBySellerId/{sellerId}")
    public Result queryBySellerId(@PathVariable("sellerId") String sellerId);


}
