package com.macro.mall.portal.mq;

import com.macro.mall.portal.config.RabbitMqConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CancelOrderSender {

    private final RabbitTemplate rabbitTemplate;

    /**
     * @param delayMillis 延时毫秒（消息在 TTL 队列停留后进入死信取消队列）
     */
    public void sendMessage(Long orderId, long delayMillis) {
        rabbitTemplate.convertAndSend(RabbitMqConfig.ORDER_TTL_DIRECT, RabbitMqConfig.CANCEL_TTL_ROUTING,
                orderId, message -> {
                    message.getMessageProperties().setExpiration(String.valueOf(delayMillis));
                    return message;
                });
    }
}
