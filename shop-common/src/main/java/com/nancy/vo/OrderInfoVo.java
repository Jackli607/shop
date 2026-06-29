package com.nancy.vo;

import java.math.BigDecimal;

/**
 * 创建订单后返回的支付信息
 */
public class OrderInfoVo {
    private Long outTradeNo;    // 订单号（商户订单号，用于支付宝）
    private BigDecimal totalAmount; // 总金额
    private String orderName;   // 订单标题

    public Long getOutTradeNo() { return outTradeNo; }
    public void setOutTradeNo(Long outTradeNo) { this.outTradeNo = outTradeNo; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getOrderName() { return orderName; }
    public void setOrderName(String orderName) { this.orderName = orderName; }
}
