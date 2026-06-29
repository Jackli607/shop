package com.nancy.controller;

import com.nancy.service.IPayService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pay")
public class PayController {

    @Autowired
    private IPayService payService;

    /**
     * 支付宝支付
     * 返回支付页面HTML表单
     */
    @GetMapping("/alipay")
    public String alipay(@RequestParam("outTradeNo") String outTradeNo,
                         @RequestParam("totalAmount") String totalAmount,
                         @RequestParam("orderName") String orderName) {
        return payService.alipay(outTradeNo, totalAmount, orderName);
    }

    /**
     * 支付宝异步通知回调
     */
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        return payService.notify(request);
    }
}
