package com.macro.mall.portal.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.portal.dto.OrderCreateParam;
import com.macro.mall.portal.model.OmsOrder;
import com.macro.mall.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public CommonResult<OmsOrder> create(@RequestBody OrderCreateParam param) {
        return orderService.create(param);
    }

    @GetMapping("/{id}")
    public CommonResult<OmsOrder> detail(@PathVariable Long id) {
        return orderService.detail(id);
    }

    @PostMapping("/{id}/pay")
    public CommonResult<Void> pay(@PathVariable Long id) {
        return orderService.pay(id);
    }
}
