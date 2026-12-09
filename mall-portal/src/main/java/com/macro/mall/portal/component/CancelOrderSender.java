package com.macro.mall.portal.component;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * 取消订单消息的发出者（基于 RocketMQ 延迟消息）
 * Created by macro on 2018/9/14.
 */
@Component
public class CancelOrderSender {
    private static Logger LOGGER = LoggerFactory.getLogger(CancelOrderSender.class);

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 发送延迟取消订单消息
     *
     * @param orderId      订单id
     * @param delayMinutes 延迟分钟数
     */
    public void sendMessage(Long orderId, int delayMinutes) {
        // 将分钟映射为 RocketMQ 延迟消息等级
        int delayLevel = resolveDelayLevel(delayMinutes);
        // 发送延迟消息，到期后由消费者取消订单
        Message<String> message = MessageBuilder.withPayload(String.valueOf(orderId)).build();
        rocketMQTemplate.syncSend(RocketMqConstant.ORDER_CANCEL_TOPIC, message, 3000, delayLevel);
        LOGGER.info("send orderId:{}, delayLevel:{}", orderId, delayLevel);
    }

    /**
     * 将超时分钟数映射为 RocketMQ 延迟等级。
     * RocketMQ 支持的延迟等级：1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
     *
     * @param minutes 超时分钟数
     * @return 延迟等级（1~18）
     */
    private int resolveDelayLevel(int minutes) {
        int[] levels = {1, 5, 10, 30, 60, 120, 180, 240, 300, 360, 420, 480, 540, 600, 1200, 1800, 3600, 7200};
        int seconds = minutes * 60;
        for (int i = 0; i < levels.length; i++) {
            if (seconds <= levels[i]) {
                return i + 1;
            }
        }
        return levels.length;
    }
}
