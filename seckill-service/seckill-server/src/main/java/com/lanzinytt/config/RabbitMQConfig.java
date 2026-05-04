package com.lanzinytt.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lanzinytt.constant.SeckillMQConstant;

@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public DirectExchange seckillExchange() {
        return new DirectExchange(SeckillMQConstant.EXCHANGE, true, false);
    }

    @Bean
    public Queue seckillOrderCreateQueue() {
        return new Queue(SeckillMQConstant.ORDER_CREATE_QUEUE, true);
    }

    @Bean
    public Binding seckillOrderCreateBinding(Queue seckillOrderCreateQueue, DirectExchange seckillExchange) {
        return BindingBuilder.bind(seckillOrderCreateQueue)
                .to(seckillExchange)
                .with(SeckillMQConstant.ORDER_CREATE_ROUTING_KEY);
    }
}
