package com.macro.mall.portal.mq;

import com.macro.mall.portal.config.RabbitMqConfig;
import com.macro.mall.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CancelOrderReceiver {

    private final OrderService orderService;

    @RabbitListener(queues = RabbitMqConfig.CANCEL_QUEUE)
    public void handle(Long orderId) {
        log.info("收到延时关单消息, orderId={}", orderId);
        orderService.cancelOrder(orderId);
    }
}
