package com.macro.mall.portal.service;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.context.UserContext;
import com.macro.mall.portal.dto.OrderCreateParam;
import com.macro.mall.portal.mapper.OmsOrderItemMapper;
import com.macro.mall.portal.mapper.OmsOrderMapper;
import com.macro.mall.portal.model.OmsOrder;
import com.macro.mall.portal.model.OmsOrderItem;
import com.macro.mall.portal.mq.CancelOrderSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    /** 演示用：30 秒未支付自动关单（正式环境可改成 30 分钟） */
    private static final long CANCEL_DELAY_MS = 30_000L;

    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final CancelOrderSender cancelOrderSender;

    @Transactional(rollbackFor = Exception.class)
    public CommonResult<OmsOrder> create(OrderCreateParam param) {
        Long memberId = UserContext.getUserId();
        if (memberId == null) {
            return CommonResult.unauthorized("请先登录");
        }
        if (param.getQuantity() == null || param.getQuantity() < 1) {
            param.setQuantity(1);
        }
        int amount = param.getProductPrice() * param.getQuantity();

        OmsOrder order = new OmsOrder();
        order.setMemberId(memberId);
        order.setOrderSn("OMS" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        order.setTotalAmount(amount);
        order.setStatus(0);
        order.setCreateTime(new Date());
        orderMapper.insert(order);

        OmsOrderItem item = new OmsOrderItem();
        item.setOrderId(order.getId());
        item.setProductId(param.getProductId());
        item.setProductName(param.getProductName());
        item.setProductPrice(param.getProductPrice());
        item.setQuantity(param.getQuantity());
        orderItemMapper.insert(item);

        cancelOrderSender.sendMessage(order.getId(), CANCEL_DELAY_MS);
        log.info("订单已创建并发送延时关单, orderId={}, delayMs={}", order.getId(), CANCEL_DELAY_MS);
        return CommonResult.success(order, "下单成功，请在 30 秒内支付（演示）");
    }

    public void cancelOrder(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        if (order.getStatus() != null && order.getStatus() == 0) {
            order.setStatus(2);
            orderMapper.updateById(order);
            log.info("订单已自动取消, orderId={}", orderId);
        }
    }

    public CommonResult<OmsOrder> detail(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return CommonResult.failed("订单不存在");
        }
        return CommonResult.success(order);
    }

    public CommonResult<Void> pay(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return CommonResult.failed("订单不存在");
        }
        if (order.getStatus() != 0) {
            return CommonResult.failed("订单状态不允许支付");
        }
        order.setStatus(1);
        orderMapper.updateById(order);
        return CommonResult.success(null, "支付成功");
    }
}
