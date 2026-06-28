package com.nancy.feignclients;

import com.nancy.fallback.UserFeignClientFallBack;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(value = "user-service",path = "/user",fallbackFactory = UserFeignClientFallBack.class)
public interface UserFeignClient {
    @GetMapping("/queryByUsername/{username}")
    public Result queryByUsername(@PathVariable("username") String username);


}
