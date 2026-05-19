package com.iot.controller;

import com.iot.common.RequireRole;
import com.iot.common.Result;
import com.iot.entity.DeviceGroup;
import com.iot.service.DeviceGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/device-groups")
public class DeviceGroupController {

    @Autowired
    private DeviceGroupService deviceGroupService;

    @GetMapping
    public Result<List<DeviceGroup>> list() {
        return Result.ok(deviceGroupService.list());
    }

    @GetMapping("/{id}")
    public Result<DeviceGroup> getById(@PathVariable Long id) {
        return Result.ok(deviceGroupService.getById(id));
    }

    @PostMapping
    @RequireRole("admin")
    public Result<?> add(@RequestBody DeviceGroup group) {
        deviceGroupService.save(group);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    public Result<?> update(@PathVariable Long id, @RequestBody DeviceGroup group) {
        group.setId(id);
        deviceGroupService.updateById(group);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<?> delete(@PathVariable Long id) {
        deviceGroupService.removeById(id);
        return Result.ok();
    }
}
