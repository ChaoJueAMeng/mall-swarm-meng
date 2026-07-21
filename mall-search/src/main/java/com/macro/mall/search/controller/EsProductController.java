package com.macro.mall.search.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.search.domain.EsProduct;
import com.macro.mall.search.service.EsProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/esProduct")
@RequiredArgsConstructor
public class EsProductController {

    private final EsProductService esProductService;

    @PostMapping("/importAll")
    public CommonResult<Integer> importAll() {
        return CommonResult.success(esProductService.importAll(), "导入成功");
    }

    @GetMapping("/search")
    public CommonResult<List<EsProduct>> search(@RequestParam(required = false) String keyword) {
        return CommonResult.success(esProductService.search(keyword));
    }
}
