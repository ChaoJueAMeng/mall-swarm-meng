package com.macro.mall.auth.feign;

import com.macro.mall.common.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "mall-portal")
public interface PortalAuthClient {

    @GetMapping("/sso/loadByUsername")
    CommonResult<Map<String, Object>> loadByUsername(@RequestParam("username") String username);
}
