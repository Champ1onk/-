package com.iot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.entity.DeviceStatus;

import java.time.LocalDateTime;

public interface DeviceStatusService extends IService<DeviceStatus> {
    DeviceStatus getLatestStatus(Long deviceId);
    IPage<DeviceStatus> getHistory(Page<DeviceStatus> page, Long deviceId, LocalDateTime startTime, LocalDateTime endTime);
}
