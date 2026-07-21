package com.macro.mall.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.admin.dto.LoginParam;
import com.macro.mall.admin.mapper.UmsAdminMapper;
import com.macro.mall.admin.model.UmsAdmin;
import com.macro.mall.admin.service.AdminService;
import com.macro.mall.common.api.CommonResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UmsAdminMapper adminMapper;

    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginParam param) {
        return adminService.login(param.getUsername(), param.getPassword());
    }

    /** 供 mall-auth Feign 拉取用户（含密码摘要），勿对公网暴露敏感语义 */
    @GetMapping("/loadByUsername")
    public CommonResult<Map<String, Object>> loadByUsername(@RequestParam String username) {
        UmsAdmin admin = adminMapper.selectOne(new LambdaQueryWrapper<UmsAdmin>()
                .eq(UmsAdmin::getUsername, username));
        if (admin == null) {
            return CommonResult.failed("用户不存在");
        }
        Map<String, Object> data = new HashMap<>(4);
        data.put("id", admin.getId());
        data.put("username", admin.getUsername());
        data.put("password", admin.getPassword());
        return CommonResult.success(data);
    }
}
