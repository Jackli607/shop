package com.nancy.dto;

import java.util.List;

/**
 * 店铺维度的购物车分组
 * 一个店铺对应一个 CartShopItem，内含该店铺下所有商品条目
 */
public class CartShopItem {
    /** 商家ID */
    private String sellerId;
    /** 商家名称（前端展示用） */
    private String sellerName;
    /** 该店铺下的购物车商品列表 */
    private List<CartGoodsItem> goodsItemList;

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public List<CartGoodsItem> getGoodsItemList() { return goodsItemList; }
    public void setGoodsItemList(List<CartGoodsItem> goodsItemList) { this.goodsItemList = goodsItemList; }
}
