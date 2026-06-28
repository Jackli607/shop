package com.nancy.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.nancy.dto.CartGoodsItem;
import com.nancy.dto.CartShopItem;
import com.nancy.feignclients.ItemFeignClient;
import com.nancy.pojo.TbItem;
import com.nancy.service.ICartService;
import com.nancy.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements ICartService {

    private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);
    private static final String CART_KEY = "carts";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ItemFeignClient itemFeignClient;

    @Override
    public List<CartShopItem> addGoodsToCartList(String userId, Long itemId, Integer num) {
        // 1. 获取 Redis 中现有的购物车数据
        List<CartShopItem> cartList = findCartListByUserId(userId);

        // 2. 查询商品SKU信息
        TbItem item = findItemById(itemId);
        if (item == null) {
            log.warn("商品不存在: itemId={}", itemId);
            return cartList;
        }

        // 3. 查找当前商品所属商家是否已在购物车中
        CartShopItem shopItem = findShopInCartList(cartList, item.getSellerId());

        if (shopItem == null) {
            // 商家不存在 → 新建商家分组
            shopItem = new CartShopItem();
            shopItem.setSellerId(item.getSellerId());
            shopItem.setSellerName(item.getSeller());
            List<CartGoodsItem> goodsList = new ArrayList<>();
            goodsList.add(createCartGoodsItem(item, num));
            shopItem.setGoodsItemList(goodsList);
            cartList.add(shopItem);
        } else {
            // 商家存在 → 查找该商家中是否已有此商品
            CartGoodsItem goodsItem = findGoodsInShopList(shopItem.getGoodsItemList(), itemId);
            if (goodsItem != null) {
                // 商品已存在 → 增加数量
                goodsItem.setNum(goodsItem.getNum() + num);
                goodsItem.setTotalFee(goodsItem.getPrice().multiply(new BigDecimal(goodsItem.getNum())));
            } else {
                // 商品不存在 → 新建条目
                shopItem.getGoodsItemList().add(createCartGoodsItem(item, num));
            }
        }

        // 4. 保存回 Redis
        String cartJson = JSONUtil.toJsonStr(cartList);
        stringRedisTemplate.opsForHash().put(CART_KEY, userId, cartJson);

        return cartList;
    }

    @Override
    public List<CartShopItem> findCartListByUserId(String userId) {
        String cartJson = (String) stringRedisTemplate.opsForHash().get(CART_KEY, userId);
        if (cartJson == null || cartJson.isEmpty()) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(JSONUtil.parseArray(cartJson), CartShopItem.class);
    }

    @Override
    public List<CartShopItem> updateCartItemNum(String userId, Long itemId, Integer num) {
        List<CartShopItem> cartList = findCartListByUserId(userId);
        for (CartShopItem shop : cartList) {
            for (CartGoodsItem goods : shop.getGoodsItemList()) {
                if (goods.getItemId() != null && goods.getItemId().equals(itemId)) {
                    goods.setNum(num);
                    goods.setTotalFee(goods.getPrice().multiply(new BigDecimal(num)));
                    // 保存回 Redis
                    stringRedisTemplate.opsForHash().put(CART_KEY, userId, JSONUtil.toJsonStr(cartList));
                    return cartList;
                }
            }
        }
        return cartList;
    }

    @Override
    public List<CartShopItem> deleteCartItem(String userId, Long itemId) {
        List<CartShopItem> cartList = findCartListByUserId(userId);
        for (CartShopItem shop : cartList) {
            shop.getGoodsItemList().removeIf(g -> g.getItemId() != null && g.getItemId().equals(itemId));
        }
        // 移除空的商家分组
        cartList.removeIf(shop -> shop.getGoodsItemList() == null || shop.getGoodsItemList().isEmpty());
        // 保存回 Redis
        stringRedisTemplate.opsForHash().put(CART_KEY, userId, JSONUtil.toJsonStr(cartList));
        return cartList;
    }

    // ========== 辅助方法 ==========

    private TbItem findItemById(Long itemId) {
        try {
            Result result = itemFeignClient.findById(itemId);
            if (result != null && "200".equals(result.getCode()) && result.getData() != null) {
                String jsonStr = JSONUtil.toJsonStr(result.getData());
                return JSONUtil.toBean(jsonStr, TbItem.class);
            }
        } catch (Exception e) {
            log.warn("查询商品SKU失败: {}", e.getMessage());
        }
        return null;
    }

    private CartShopItem findShopInCartList(List<CartShopItem> cartList, String sellerId) {
        for (CartShopItem shop : cartList) {
            if (shop.getSellerId() != null && shop.getSellerId().equals(sellerId)) {
                return shop;
            }
        }
        return null;
    }

    private CartGoodsItem findGoodsInShopList(List<CartGoodsItem> goodsList, Long itemId) {
        for (CartGoodsItem goods : goodsList) {
            if (goods.getItemId() != null && goods.getItemId().equals(itemId)) {
                return goods;
            }
        }
        return null;
    }

    private CartGoodsItem createCartGoodsItem(TbItem item, Integer num) {
        CartGoodsItem cartItem = new CartGoodsItem();
        cartItem.setItemId(item.getId());
        cartItem.setGoodsId(item.getGoodsId());
        cartItem.setTitle(item.getTitle());
        cartItem.setPrice(item.getPrice());
        cartItem.setNum(num);
        cartItem.setTotalFee(item.getPrice().multiply(new BigDecimal(num)));
        cartItem.setPicPath(item.getImage());
        cartItem.setSellerId(item.getSellerId());
        return cartItem;
    }
}
