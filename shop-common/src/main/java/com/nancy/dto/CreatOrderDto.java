package com.nancy.dto;

import java.math.BigDecimal;

/**
 * 创建订单的请求参数
 */
public class CreatOrderDto {
    private Long addressId;
    private Integer payType;

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
    public Integer getPayType() { return payType; }
    public void setPayType(Integer payType) { this.payType = payType; }
}
