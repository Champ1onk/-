package com.iot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.Result;
import com.iot.entity.DeviceStatus;
import com.iot.service.DeviceStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/device-status")
public class DeviceStatusController {

    @Autowired
    private DeviceStatusService deviceStatusService;

    @GetMapping("/{deviceId}")
    public Result<DeviceStatus> getLatest(@PathVariable Long deviceId) {
        return Result.ok(deviceStatusService.getLatestStatus(deviceId));
    }

    @GetMapping("/{deviceId}/history")
    public Result<IPage<DeviceStatus>> getHistory(@PathVariable Long deviceId,
                                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "20") Integer pageSize,
                                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Page<DeviceStatus> page = new Page<>(pageNum, pageSize);
        return Result.ok(deviceStatusService.getHistory(page, deviceId, startTime, endTime));
    }
}
