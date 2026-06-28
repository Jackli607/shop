package com.nancy.fallback;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.feignclients.ItemFeignClient;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ItemFeignClientFallBack implements FallbackFactory<ItemFeignClient> {

    @Override
    public ItemFeignClient create(Throwable cause) {
        cause.printStackTrace();
        return new ItemFeignClient() {
            @Override
            public Result findById(Long id) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }
        };
    }
}
