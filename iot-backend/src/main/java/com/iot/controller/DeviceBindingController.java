package com.iot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.RequireRole;
import com.iot.common.Result;
import com.iot.entity.DeviceBinding;
import com.iot.service.DeviceBindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/bindings")
public class DeviceBindingController {

    @Autowired
    private DeviceBindingService bindingService;

    @GetMapping
    public Result<IPage<DeviceBinding>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              HttpServletRequest request) {
        Page<DeviceBinding> page = new Page<>(pageNum, pageSize);
        String role = request.getHeader("X-User-Role");
        String userId = request.getHeader("X-User-Id");
        if ("admin".equals(role)) {
            return Result.ok(bindingService.pageWithInfo(page));
        }
        return Result.ok(bindingService.pageByUser(page, Long.valueOf(userId)));
    }

    @PostMapping
    public Result<DeviceBinding> apply(@RequestBody DeviceBinding binding, HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        binding.setUserId(Long.valueOf(userId));
        return Result.ok(bindingService.apply(binding));
    }

    @PutMapping("/{id}/approve")
    @RequireRole("admin")
    public Result<?> approve(@PathVariable Long id, HttpServletRequest request) {
        String approverId = request.getHeader("X-User-Id");
        bindingService.approve(id, Long.valueOf(approverId));
        return Result.ok();
    }

    @PutMapping("/{id}/reject")
    @RequireRole("admin")
    public Result<?> reject(@PathVariable Long id, HttpServletRequest request) {
        String approverId = request.getHeader("X-User-Id");
        bindingService.reject(id, Long.valueOf(approverId));
        return Result.ok();
    }
}
