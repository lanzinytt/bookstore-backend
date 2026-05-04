package com.lanzinytt.mq;

import java.util.concurrent.TimeUnit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.lanzinytt.constant.SeckillMQConstant;
import com.lanzinytt.dto.SeckillOrderSubmitDTO;
import com.lanzinytt.feign.SeckillFeignClient;
import com.lanzinytt.service.OrderService;
import com.lanzinytt.vo.OrderSubmitVO;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SeckillOrderListener {

    @Autowired
    private OrderService orderService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private SeckillFeignClient seckillFeignClient;

    @RabbitListener(queues = SeckillMQConstant.ORDER_CREATE_QUEUE)
    public void handleSeckillOrder(SeckillOrderMessage message) {
        log.info("接收秒杀订单消息：{}", message);
        try {
            OrderSubmitVO submitVO = orderService.createSeckillOrder(SeckillOrderSubmitDTO.builder()
                    .requestId(message.getRequestId())
                    .activityId(message.getActivityId())
                    .customerId(message.getCustomerId())
                    .bookId(message.getBookId())
                    .seckillPrice(toCent(message.getSeckillPrice()))
                    .build());
            seckillFeignClient.markSuccess(message.getRequestId(), submitVO.getOrderId());
            stringRedisTemplate.opsForValue().set(resultKey(message.getRequestId()), "SUCCESS:" + submitVO.getOrderId(), 2, TimeUnit.DAYS);
        } catch (Exception e) {
            log.error("秒杀订单创建失败，请求ID：{}", message.getRequestId(), e);
            orderService.markSeckillOrderFailed(message.getRequestId(), message.getActivityId(), message.getCustomerId(), e.getMessage());
            seckillFeignClient.markFailed(
                    message.getRequestId(),
                    message.getActivityId(),
                    message.getCustomerId(),
                    e.getMessage() == null || e.getMessage().isBlank() ? "秒杀订单创建失败" : e.getMessage());
            stringRedisTemplate.opsForValue().set(resultKey(message.getRequestId()), e.getMessage(), 2, TimeUnit.DAYS);
        }
    }

    private Long toCent(Double amount) {
        if (amount == null) {
            return 0L;
        }
        return Math.round(amount * 100);
    }

    private String resultKey(String requestId) {
        return "seckill:result:" + requestId;
    }
}