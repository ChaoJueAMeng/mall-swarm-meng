package com.macro.mall.demo.feign;

import com.macro.mall.common.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

/**
 * 通过服务名调用 mall-admin（由 Nacos + LoadBalancer 解析实例）。
 * 注意：Feign 直连服务，不走 Gateway，因此不会自动带上网关过滤器逻辑。
 */
@FeignClient(name = "mall-admin")
public interface AdminProductFeignClient {

    @GetMapping("/product/list")
    CommonResult<List<Map<String, Object>>> listProducts();
}
