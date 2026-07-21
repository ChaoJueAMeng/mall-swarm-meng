package com.macro.mall.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.portal.dto.LoginParam;
import com.macro.mall.portal.mapper.UmsMemberMapper;
import com.macro.mall.portal.model.UmsMember;
import com.macro.mall.portal.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/sso")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final UmsMemberMapper memberMapper;

    @PostMapping("/register")
    public CommonResult<Map<String, Object>> register(@RequestBody LoginParam param) {
        return memberService.register(param.getUsername(), param.getPassword());
    }

    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@RequestBody LoginParam param) {
        return memberService.login(param.getUsername(), param.getPassword());
    }

    @GetMapping("/loadByUsername")
    public CommonResult<Map<String, Object>> loadByUsername(@RequestParam String username) {
        UmsMember member = memberMapper.selectOne(new LambdaQueryWrapper<UmsMember>()
                .eq(UmsMember::getUsername, username));
        if (member == null) {
            return CommonResult.failed("用户不存在");
        }
        Map<String, Object> data = new HashMap<>(4);
        data.put("id", member.getId());
        data.put("username", member.getUsername());
        data.put("password", member.getPassword());
        return CommonResult.success(data);
    }
}
