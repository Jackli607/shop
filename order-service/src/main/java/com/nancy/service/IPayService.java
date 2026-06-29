package com.nancy.service;

import jakarta.servlet.http.HttpServletRequest;

public interface IPayService {

    String alipay(String outTradeNo, String totalAmount, String orderName);

    String notify(HttpServletRequest request);
}
