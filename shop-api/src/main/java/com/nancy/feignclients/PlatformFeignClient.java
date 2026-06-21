package com.nancy.feignclients;

import com.nancy.fallback.PlatformFeignClientFallBack;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "platform-service", path = "/platform", fallbackFactory = PlatformFeignClientFallBack.class)
public interface PlatformFeignClient {
    @GetMapping("/queryById/{id}")
    Result queryById(@PathVariable("id") Long id);

    @GetMapping("/queryByUsername/{username}")
    Result queryByUsername(@PathVariable("username") String username);
}
