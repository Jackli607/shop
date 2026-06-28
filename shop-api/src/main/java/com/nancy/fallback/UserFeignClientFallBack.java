package com.nancy.fallback;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.feignclients.UserFeignClient;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class UserFeignClientFallBack implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        cause.printStackTrace();
        return new UserFeignClient() {
            @Override
            public Result queryByUsername(String username) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }
        };
    }
}
