package com.macro.mall.portal.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * TTL + 死信实现延时关单（对齐苍穹 / 成品 mall-portal 思路）
 */
@Configuration
public class RabbitMqConfig {

    public static final String ORDER_DIRECT = "mall.order.direct";
    public static final String ORDER_TTL_DIRECT = "mall.order.direct.ttl";
    public static final String CANCEL_QUEUE = "mall.order.cancel";
    public static final String CANCEL_TTL_QUEUE = "mall.order.cancel.ttl";
    public static final String CANCEL_ROUTING = "mall.order.cancel";
    public static final String CANCEL_TTL_ROUTING = "mall.order.cancel.ttl";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DirectExchange orderDirect() {
        return ExchangeBuilder.directExchange(ORDER_DIRECT).durable(true).build();
    }

    @Bean
    public DirectExchange orderTtlDirect() {
        return ExchangeBuilder.directExchange(ORDER_TTL_DIRECT).durable(true).build();
    }

    @Bean
    public Queue cancelQueue() {
        return QueueBuilder.durable(CANCEL_QUEUE).build();
    }

    @Bean
    public Queue cancelTtlQueue() {
        return QueueBuilder.durable(CANCEL_TTL_QUEUE)
                .withArgument("x-dead-letter-exchange", ORDER_DIRECT)
                .withArgument("x-dead-letter-routing-key", CANCEL_ROUTING)
                .build();
    }

    @Bean
    public Binding cancelBinding(DirectExchange orderDirect, Queue cancelQueue) {
        return BindingBuilder.bind(cancelQueue).to(orderDirect).with(CANCEL_ROUTING);
    }

    @Bean
    public Binding cancelTtlBinding(DirectExchange orderTtlDirect, Queue cancelTtlQueue) {
        return BindingBuilder.bind(cancelTtlQueue).to(orderTtlDirect).with(CANCEL_TTL_ROUTING);
    }
}
