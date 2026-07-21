package com.macro.mall.admin.controller;

import com.macro.mall.admin.domain.Product;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * 演示业务接口：需经网关携带 JWT 访问。
 * 网关会把用户名写入 X-User-Name 请求头。
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @GetMapping("/list")
    public CommonResult<List<Product>> list(
            @RequestHeader(value = AuthConstant.USER_HEADER, required = false) String username) {
        List<Product> products = Arrays.asList(
                new Product(1L, "小米手环", 19900, "演示商品，价格单位：分"),
                new Product(2L, "机械键盘", 39900, "阶段 0 内存数据，阶段 2 改为 MySQL")
        );
        return CommonResult.success(products, "当前用户: " + (username == null ? "未知" : username));
    }
}
