package com.nancy.mq.consumer;

import com.nancy.mapper.TbOrderMapper;
import com.nancy.pojo.TbOrder;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
        consumerGroup = "consumer-group-order-check",
        topic = "order",
        selectorExpression = "check")
public class OrderCheckConsumer implements RocketMQListener<Long> {

    private static final Logger log = LoggerFactory.getLogger(OrderCheckConsumer.class);

    @Autowired
    private TbOrderMapper tbOrderMapper;

    @Override
    public void onMessage(Long orderId) {
        log.info("延迟关单检查: orderId={}", orderId);
        TbOrder tbOrder = tbOrderMapper.selectByPrimaryKey(orderId);
        if (tbOrder == null) {
            log.warn("订单不存在: {}", orderId);
            return;
        }
        if (TbOrder.UN_PAY.equals(tbOrder.getStatus())) {
            tbOrder.setStatus(TbOrder.PAY_TIMEOUT);
            tbOrderMapper.updateByPrimaryKeySelective(tbOrder);
            log.info("订单超时关闭: {}", orderId);
        } else {
            log.info("订单已支付，不处理: {}", orderId);
        }
    }
}
