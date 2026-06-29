package com.nancy.service.impl;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.nancy.config.AlipayConfigs;
import com.nancy.mapper.TbOrderMapper;
import com.nancy.pojo.TbOrder;
import com.nancy.service.IPayService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class PayServiceImpl implements IPayService {

    private static final Logger log = LoggerFactory.getLogger(PayServiceImpl.class);

    @Autowired
    private TbOrderMapper orderMapper;

    @Override
    public String alipay(String outTradeNo, String totalAmount, String orderName) {
        try {
            AlipayClient alipayClient = new DefaultAlipayClient(AlipayConfigs.getAlipayConfig());
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            // 支付成功后的浏览器重定向地址
            request.setReturnUrl("http://localhost/paysuccess.html");
            // 异步通知回调地址（需使用 natapp 内网穿透）
            request.setNotifyUrl("http://你的natapp地址/pay/notify");

            AlipayTradePagePayModel model = new AlipayTradePagePayModel();
            model.setOutTradeNo(outTradeNo);
            model.setTotalAmount(totalAmount);
            model.setSubject(orderName);
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            request.setBizModel(model);

            AlipayTradePagePayResponse response = alipayClient.pageExecute(request, "POST");
            if (response.isSuccess()) {
                log.info("支付宝支付调用成功, outTradeNo={}", outTradeNo);
                return response.getBody(); // 返回支付表单HTML
            } else {
                log.error("支付宝支付调用失败: {}", response.getBody());
                return "error";
            }
        } catch (Exception e) {
            log.error("支付宝支付异常", e);
            return "error";
        }
    }

    @Override
    public String notify(HttpServletRequest request) {
        try {
            // 将支付宝POST参数转为Map
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext();) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            // 验签（确保请求来自支付宝且未被篡改）
            boolean signVerified = AlipaySignature.rsaCheckV1(
                params,
                AlipayConfigs.getAlipayConfig().getAlipayPublicKey(),
                AlipayConfigs.getAlipayConfig().getCharset(),
                AlipayConfigs.getAlipayConfig().getSignType()
            );

            if (signVerified) {
                String tradeStatus = params.get("trade_status");
                String orderId = params.get("out_trade_no");

                if ("TRADE_SUCCESS".equals(tradeStatus)) {
                    log.info("订单支付成功: {}", orderId);
                    // 修改订单状态为已支付
                    TbOrder tbOrder = new TbOrder();
                    tbOrder.setOrderId(Long.valueOf(orderId));
                    tbOrder.setStatus(TbOrder.HAS_PAY);
                    tbOrder.setPaymentTime(new Date());
                    tbOrder.setUpdateTime(new Date());
                    orderMapper.updateByPrimaryKeySelective(tbOrder);
                } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                    log.info("订单关闭: {}", orderId);
                    orderMapper.updateStatusByPrimaryKey(Long.valueOf(orderId), TbOrder.PAY_TIMEOUT);
                }
                return "success";
            } else {
                log.warn("支付宝通知验签失败");
                return "error";
            }
        } catch (Exception e) {
            log.error("支付宝异步通知处理异常", e);
            return "error";
        }
    }
}
