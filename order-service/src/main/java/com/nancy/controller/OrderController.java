package com.nancy.controller;

import com.nancy.dto.CreatOrderDto;
import com.nancy.service.IOrderService;
import com.nancy.util.Result;
import com.nancy.vo.OrderInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private IOrderService orderService;

    @PostMapping("/createOrder")
    public Result createOrder(@RequestBody CreatOrderDto creatOrderDto) {
        OrderInfoVo orderInfoVo = orderService.createOrder(creatOrderDto);
        return Result.success(orderInfoVo);
    }
}
