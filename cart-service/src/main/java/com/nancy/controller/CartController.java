package com.nancy.controller;

import com.nancy.dto.CartGoodsItem;
import com.nancy.dto.CartShopItem;
import com.nancy.service.ICartService;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class CartController {

    @Autowired
    private ICartService cartService;

    /**
     * 添加商品到购物车
     * POST /cart/addGoodsToCartList?userId=xxx&itemId=xxx&num=xxx
     */
    @PostMapping("/cart/addGoodsToCartList")
    public Result addGoodsToCartList(@RequestBody Map<String, Object> params) {
        Object userIdObj = params.get("userId");
        Object itemIdObj = params.get("itemId");
        Object numObj = params.get("num");
        if (userIdObj == null || itemIdObj == null || numObj == null) {
            return Result.fail("50000", "参数不完整（需要 userId, itemId, num）");
        }
        String userId = userIdObj.toString();
        Long itemId = Long.valueOf(itemIdObj.toString());
        Integer num = Integer.valueOf(numObj.toString());
        List<CartShopItem> cartList = cartService.addGoodsToCartList(userId, itemId, num);
        return Result.success(cartList);
    }

    /**
     * 查询购物车列表
     * GET /cart/findCartList?userId=xxx
     */
    @GetMapping("/cart/findCartList")
    public Result findCartList(@RequestParam("userId") String userId) {
        List<CartShopItem> cartList = cartService.findCartListByUserId(userId);
        return Result.success(cartList);
    }

    /**
     * 修改购物车商品数量
     */
    @PostMapping("/cart/updateCartItemNum")
    public Result updateCartItemNum(@RequestBody Map<String, Object> params) {
        Object userIdObj = params.get("userId");
        Object itemIdObj = params.get("itemId");
        Object numObj = params.get("num");
        if (userIdObj == null || itemIdObj == null || numObj == null) {
            return Result.fail("50000", "参数不完整");
        }
        String userId = userIdObj.toString();
        Long itemId = Long.valueOf(itemIdObj.toString());
        Integer num = Integer.valueOf(numObj.toString());
        List<CartShopItem> cartList = cartService.updateCartItemNum(userId, itemId, num);
        return Result.success(cartList);
    }

    /**
     * 删除购物车中的商品
     */
    @PostMapping("/cart/deleteCartItem")
    public Result deleteCartItem(@RequestBody Map<String, Object> params) {
        Object userIdObj = params.get("userId");
        Object itemIdObj = params.get("itemId");
        if (userIdObj == null || itemIdObj == null) {
            return Result.fail("50000", "参数不完整");
        }
        String userId = userIdObj.toString();
        Long itemId = Long.valueOf(itemIdObj.toString());
        List<CartShopItem> cartList = cartService.deleteCartItem(userId, itemId);
        return Result.success(cartList);
    }

    /**
     * 结算页数据（购物车列表 + 总金额）
     * GET /cart/checkout?userId=xxx
     */
    @GetMapping("/cart/checkout")
    public Result checkout(@RequestParam("userId") String userId) {
        List<CartShopItem> cartList = cartService.findCartListByUserId(userId);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("cartList", cartList);
        // 计算总金额
        double total = 0;
        for (CartShopItem shop : cartList) {
            for (CartGoodsItem item : shop.getGoodsItemList()) {
                total += item.getPrice().doubleValue() * item.getNum();
            }
        }
        result.put("totalPrice", total);
        result.put("totalNum", cartList.stream()
            .flatMap(s -> s.getGoodsItemList().stream())
            .mapToInt(CartGoodsItem::getNum).sum());
        return Result.success(result);
    }
}
