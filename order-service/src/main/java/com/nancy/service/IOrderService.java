package com.nancy.service;

import com.nancy.dto.CreatOrderDto;
import com.nancy.vo.OrderInfoVo;

public interface IOrderService {
    OrderInfoVo createOrder(CreatOrderDto creatOrderDto);
}
