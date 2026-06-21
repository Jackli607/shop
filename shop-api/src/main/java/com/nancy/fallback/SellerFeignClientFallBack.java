package com.nancy.fallback;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.feignclients.SellerFeignClient;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class SellerFeignClientFallBack implements FallbackFactory<SellerFeignClient> {

    @Override
    public SellerFeignClient create(Throwable cause) {
        cause.printStackTrace();
        return new SellerFeignClient() {
            @Override
            public Result queryBySellerId(String sellerId) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }
        };
    }
}
