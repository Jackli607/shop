package com.nancy.service;

import com.nancy.dto.CartShopItem;

import java.util.List;

public interface ICartService {
    /**
     * 添加商品到购物车
     * @param userId 用户ID
     * @param itemId SKU商品ID
     * @param num 数量
     * @return 购物车列表
     */
    List<CartShopItem> addGoodsToCartList(String userId, Long itemId, Integer num);

    /**
     * 从 Redis 查询购物车列表
     */
    List<CartShopItem> findCartListByUserId(String userId);

    /**
     * 修改购物车商品数量
     */
    List<CartShopItem> updateCartItemNum(String userId, Long itemId, Integer num);

    /**
     * 删除购物车中的商品
     */
    List<CartShopItem> deleteCartItem(String userId, Long itemId);
}
