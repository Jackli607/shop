package com.nancy.service.impl;

import com.nancy.constant.CodeMsgConstant;
import com.nancy.dto.CreatOrderDto;
import com.nancy.dto.LoginInfo;
import com.nancy.dto.ReduceStockDto;
import com.nancy.exception.BusinessException;
import com.nancy.feignclients.ItemFeignClient;
import com.nancy.mapper.TbOrderItemMapper;
import com.nancy.mapper.TbOrderMapper;
import com.nancy.pojo.TbOrder;
import com.nancy.pojo.TbOrderItem;
import com.nancy.service.IOrderService;
import com.nancy.util.IdWorker;
import com.nancy.util.Result;
import com.nancy.dto.CartGoodsItem;
import com.nancy.dto.CartShopItem;
import com.nancy.vo.OrderInfoVo;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl implements IOrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private TbOrderMapper orderMapper;
    @Autowired
    private TbOrderItemMapper orderItemMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ItemFeignClient itemFeignClient;
    @Autowired
    private IdWorker idWorker;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional
    public OrderInfoVo createOrder(CreatOrderDto creatOrderDto) {
        // 1. 获取当前登录用户
        LoginInfo loginInfo = (LoginInfo) SecurityUtils.getSubject().getPrincipal();
        String userId = loginInfo.getUserId();

        // 2. 从 Redis 获取购物车数据
        String cartJson = (String) stringRedisTemplate.opsForHash().get("carts", userId);
        if (cartJson == null || cartJson.isEmpty()) {
            throw new BusinessException(CodeMsgConstant.CART_NO_GOODS.getMsg(), CodeMsgConstant.CART_NO_GOODS.getCode());
        }
        List<CartShopItem> cartList = cn.hutool.json.JSONUtil.toList(
            cn.hutool.json.JSONUtil.parseArray(cartJson), CartShopItem.class);

        // 3. 构造订单
        TbOrder tbOrder = new TbOrder();
        long orderId = idWorker.nextId();
        tbOrder.setOrderId(orderId);
        tbOrder.setPaymentType(creatOrderDto.getPayType() != null ? creatOrderDto.getPayType().toString() : "1");
        tbOrder.setStatus(TbOrder.UN_PAY);
        Date now = new Date();
        tbOrder.setCreateTime(now);
        tbOrder.setUpdateTime(now);
        tbOrder.setUserId(userId);
        tbOrder.setSourceType("2");
        // 收货信息使用默认或从user-service地址查询（简化处理）
        tbOrder.setReceiverAreaName("默认地址");
        tbOrder.setReceiver("用户");
        tbOrder.setReceiverMobile("");

        // 4. 构造订单明细 + 计算总价
        List<TbOrderItem> orderItems = new ArrayList<>();
        BigDecimal totalFee = BigDecimal.ZERO;
        List<ReduceStockDto> stockDtos = new ArrayList<>();

        for (CartShopItem shop : cartList) {
            for (CartGoodsItem goodsItem : shop.getGoodsItemList()) {
                TbOrderItem item = new TbOrderItem();
                item.setOrderId(orderId);
                item.setItemId(goodsItem.getItemId());
                item.setGoodsId(goodsItem.getGoodsId());
                item.setTitle(goodsItem.getTitle());
                item.setPrice(goodsItem.getPrice());
                item.setNum(goodsItem.getNum());
                item.setTotalFee(goodsItem.getTotalFee());
                item.setPicPath(goodsItem.getPicPath());
                item.setSellerId(goodsItem.getSellerId());
                orderItems.add(item);

                totalFee = totalFee.add(goodsItem.getTotalFee());

                ReduceStockDto dto = new ReduceStockDto();
                dto.setId(goodsItem.getItemId());
                dto.setNum(goodsItem.getNum());
                stockDtos.add(dto);
            }
        }
        tbOrder.setPayment(totalFee);

        // 5. 保存订单
        orderMapper.insert(tbOrder);
        orderItemMapper.batchInsert(orderItems);

        // 6. 远程扣减库存
        try {
            Result result = itemFeignClient.reduceStock(stockDtos);
            log.info("扣减库存结果: {}", result != null ? result.getCode() : "null");
        } catch (Exception e) {
            log.warn("扣减库存调用失败（order-service 独立模式，不影响订单创建）: {}", e.getMessage());
        }

        // 7. 清空购物车
        stringRedisTemplate.opsForHash().delete("carts", userId);

        // 8. 返回支付信息
        OrderInfoVo orderInfoVo = new OrderInfoVo();
        orderInfoVo.setOutTradeNo(orderId);
        orderInfoVo.setTotalAmount(totalFee);
        orderInfoVo.setOrderName("商城订单");
        return orderInfoVo;
    }
}
