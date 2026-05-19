package com.iot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.RequireRole;
import com.iot.common.Result;
import com.iot.entity.Device;
import com.iot.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<IPage<Device>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String deviceName,
                                       @RequestParam(required = false) String deviceType) {
        Page<Device> page = new Page<>(pageNum, pageSize);
        IPage<Device> result = deviceService.pageWithGroup(page, deviceName, deviceType);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<Device> getById(@PathVariable Long id) {
        return Result.ok(deviceService.getById(id));
    }

    @PostMapping
    @RequireRole("admin")
    public Result<?> add(@RequestBody Device device) {
        deviceService.addDevice(device);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    public Result<?> update(@PathVariable Long id, @RequestBody Device device) {
        device.setId(id);
        deviceService.updateDevice(device);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<?> delete(@PathVariable Long id) {
        deviceService.removeById(id);
        return Result.ok();
    }
}
