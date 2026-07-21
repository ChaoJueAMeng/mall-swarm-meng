package com.macro.mall.demo.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.demo.feign.AdminProductFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class DemoController {

    private final AdminProductFeignClient adminProductFeignClient;

    /** 白名单接口：验证 demo 服务本身可访问 */
    @GetMapping("/hello")
    public CommonResult<String> hello() {
        return CommonResult.success("hello from mall-demo");
    }

    /**
     * Feign 调用 mall-admin 的商品列表。
     * 经网关访问时仍需 JWT；demo 服务内部 Feign 直连 admin 时不经过网关。
     */
    @GetMapping("/feign/products")
    public CommonResult<Map<String, Object>> feignProducts() {
        CommonResult<?> remote = adminProductFeignClient.listProducts();
        Map<String, Object> data = new HashMap<>(4);
        data.put("from", "mall-demo via OpenFeign -> mall-admin");
        data.put("remote", remote);
        return CommonResult.success(data);
    }
}
