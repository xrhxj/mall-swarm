package com.macro.mall.portal.component;

/**
 * RocketMQ 消息队列常量配置
 * Created by macro on 2026/12/9.
 */
public class RocketMqConstant {

    /**
     * 取消订单消息的 Topic
     */
    public static final String ORDER_CANCEL_TOPIC = "mall.order.cancel";

    /**
     * 取消订单消息的消费组
     */
    public static final String ORDER_CANCEL_CONSUMER_GROUP = "mall-order-cancel-group";

    private RocketMqConstant() {
    }
}
