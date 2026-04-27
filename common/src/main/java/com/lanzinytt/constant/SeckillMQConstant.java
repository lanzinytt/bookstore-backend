package com.lanzinytt.constant;

/**
 * 秒杀相关 MQ 常量（跨服务共享）
 */
public final class SeckillMQConstant {

    private SeckillMQConstant() {
    }

    public static final String EXCHANGE = "seckill.exchange";
    public static final String ORDER_CREATE_QUEUE = "seckill.order.create.queue";
    public static final String ORDER_CREATE_ROUTING_KEY = "seckill.order.create";
}
