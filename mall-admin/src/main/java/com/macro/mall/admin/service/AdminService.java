package com.macro.mall.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.admin.mapper.UmsAdminMapper;
import com.macro.mall.admin.model.UmsAdmin;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UmsAdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    public CommonResult<Map<String, Object>> login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return CommonResult.failed("用户名或密码不能为空");
        }
        UmsAdmin admin = adminMapper.selectOne(new LambdaQueryWrapper<UmsAdmin>()
                .eq(UmsAdmin::getUsername, username));
        if (admin == null || !passwordEncoder.matches(password, admin.getPassword())) {
            return CommonResult.failed("用户名或密码错误");
        }
        String token = JwtUtil.createToken(admin.getId(), admin.getUsername(), AuthConstant.CLIENT_ADMIN);
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        data.put("tokenHead", AuthConstant.JWT_TOKEN_PREFIX);
        data.put("username", admin.getUsername());
        return CommonResult.success(data, "登录成功");
    }
}
