package com.macro.mall.auth.controller;

import com.macro.mall.auth.dto.TokenRequest;
import com.macro.mall.auth.feign.AdminAuthClient;
import com.macro.mall.auth.feign.PortalAuthClient;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 简化版 OAuth2 password 模式：统一发 JWT。
 * 正式 mall-swarm 使用 Spring Security OAuth2；此处用相同路径约定，便于后续对照升级。
 */
@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class AuthController {

    private final AdminAuthClient adminAuthClient;
    private final PortalAuthClient portalAuthClient;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/token")
    public CommonResult<Map<String, Object>> token(@RequestBody TokenRequest request) {
        if (!"password".equals(request.getGrant_type())) {
            return CommonResult.failed("仅支持 grant_type=password");
        }
        if (!StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            return CommonResult.failed("用户名或密码不能为空");
        }

        String clientId = request.getClient_id();
        CommonResult<Map<String, Object>> userResult;
        String clientType;
        if ("portal".equalsIgnoreCase(clientId)) {
            userResult = portalAuthClient.loadByUsername(request.getUsername());
            clientType = AuthConstant.CLIENT_PORTAL;
        } else {
            userResult = adminAuthClient.loadByUsername(request.getUsername());
            clientType = AuthConstant.CLIENT_ADMIN;
        }

        if (userResult == null || userResult.getCode() != 200 || userResult.getData() == null) {
            return CommonResult.failed("用户不存在");
        }
        Map<String, Object> user = userResult.getData();
        String encodedPassword = String.valueOf(user.get("password"));
        if (!passwordEncoder.matches(request.getPassword(), encodedPassword)) {
            return CommonResult.failed("用户名或密码错误");
        }

        Long userId = Long.valueOf(String.valueOf(user.get("id")));
        String username = String.valueOf(user.get("username"));
        String token = JwtUtil.createToken(userId, username, clientType);

        Map<String, Object> data = new HashMap<>(8);
        data.put("access_token", token);
        data.put("token_type", "Bearer");
        data.put("expires_in", AuthConstant.JWT_EXPIRATION / 1000);
        data.put("client_type", clientType);
        return CommonResult.success(data);
    }
}
