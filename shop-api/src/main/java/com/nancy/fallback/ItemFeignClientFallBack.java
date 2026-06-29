package com.nancy.fallback;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.dto.ReduceStockDto;
import com.nancy.feignclients.ItemFeignClient;
import com.nancy.util.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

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

            @Override
            public Result reduceStock(List<ReduceStockDto> reduceStockDtos) {
                return Result.fail(CodeMsgConstant.FEIGN_ERROR);
            }
        };
    }
}
