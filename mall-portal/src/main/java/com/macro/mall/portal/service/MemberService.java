package com.macro.mall.portal.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.util.JwtUtil;
import com.macro.mall.portal.mapper.UmsMemberMapper;
import com.macro.mall.portal.model.UmsMember;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final UmsMemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    public CommonResult<Map<String, Object>> register(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return CommonResult.failed("用户名或密码不能为空");
        }
        Long count = memberMapper.selectCount(new LambdaQueryWrapper<UmsMember>()
                .eq(UmsMember::getUsername, username));
        if (count != null && count > 0) {
            return CommonResult.failed("用户名已存在");
        }
        UmsMember member = new UmsMember();
        member.setUsername(username);
        member.setPassword(passwordEncoder.encode(password));
        member.setNickname(username);
        member.setCreateTime(new Date());
        memberMapper.insert(member);
        return login(username, password);
    }

    public CommonResult<Map<String, Object>> login(String username, String password) {
        UmsMember member = memberMapper.selectOne(new LambdaQueryWrapper<UmsMember>()
                .eq(UmsMember::getUsername, username));
        if (member == null || !passwordEncoder.matches(password, member.getPassword())) {
            return CommonResult.failed("用户名或密码错误");
        }
        String token = JwtUtil.createToken(member.getId(), member.getUsername(), AuthConstant.CLIENT_PORTAL);
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        data.put("tokenHead", AuthConstant.JWT_TOKEN_PREFIX);
        data.put("username", member.getUsername());
        return CommonResult.success(data, "登录成功");
    }
}
