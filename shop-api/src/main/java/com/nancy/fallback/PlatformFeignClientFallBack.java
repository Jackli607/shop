package com.nancy.fallback;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.feignclients.PlatformFeignClient;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class PlatformFeignClientFallBack implements FallbackFactory<PlatformFeignClient> {

    @Override
    public PlatformFeignClient create(Throwable cause) {
        cause.printStackTrace();
        return new PlatformFeignClient() {
            @Override
            public Result queryById(Long id) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }

            @Override
            public Result queryByUsername(String username) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }
        };
    }
}
