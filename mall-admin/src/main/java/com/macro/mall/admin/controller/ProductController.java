package com.macro.mall.admin.controller;

import com.macro.mall.admin.model.PmsProduct;
import com.macro.mall.admin.service.ProductService;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.context.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public CommonResult<List<PmsProduct>> list() {
        return CommonResult.success(productService.listPublished(),
                "当前用户: " + UserContext.getUsername());
    }

    @GetMapping("/{id}")
    public CommonResult<PmsProduct> detail(@PathVariable Long id) {
        PmsProduct product = productService.getById(id);
        if (product == null) {
            return CommonResult.failed("商品不存在");
        }
        return CommonResult.success(product);
    }

    @PostMapping
    public CommonResult<Void> create(@RequestBody PmsProduct product) {
        productService.create(product);
        return CommonResult.success(null, "创建成功");
    }

    @PutMapping("/{id}")
    public CommonResult<Void> update(@PathVariable Long id, @RequestBody PmsProduct product) {
        product.setId(id);
        productService.update(product);
        return CommonResult.success(null, "更新成功");
    }

    @DeleteMapping("/{id}")
    public CommonResult<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return CommonResult.success(null, "删除成功");
    }
}
