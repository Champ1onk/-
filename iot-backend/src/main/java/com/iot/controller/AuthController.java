package com.iot.controller;

import com.iot.common.Result;
import com.iot.entity.SysUser;
import com.iot.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody SysUser user) {
        SysUser loginUser = sysUserService.login(user.getUsername(), user.getPassword());
        Map<String, Object> map = new HashMap<>();
        map.put("userId", loginUser.getId());
        map.put("username", loginUser.getUsername());
        map.put("nickname", loginUser.getNickname());
        map.put("role", loginUser.getRole());
        return Result.ok(map);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        sysUserService.register(user);
        return Result.ok();
    }
}
