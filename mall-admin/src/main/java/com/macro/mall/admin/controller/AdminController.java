package com.macro.mall.admin.controller;

import com.macro.mall.admin.dto.LoginParam;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.util.JwtUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 演示登录：账号 admin / 密码 123456
 * 阶段 2 会改成查库 + 密码加密。
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginParam param) {
        if (!"admin".equals(param.getUsername()) || !"123456".equals(param.getPassword())) {
            return CommonResult.failed("用户名或密码错误");
        }
        String token = JwtUtil.createToken(1L, param.getUsername());
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        data.put("tokenHead", AuthConstant.JWT_TOKEN_PREFIX);
        data.put("username", param.getUsername());
        return CommonResult.success(data, "登录成功");
    }
}
