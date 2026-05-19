package com.iot.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.entity.DeviceStatus;
import com.iot.mapper.DeviceStatusMapper;
import com.iot.service.DeviceStatusService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DeviceStatusServiceImpl extends ServiceImpl<DeviceStatusMapper, DeviceStatus> implements DeviceStatusService {

    @Override
    public DeviceStatus getLatestStatus(Long deviceId) {
        return baseMapper.selectLatestByDeviceId(deviceId);
    }

    @Override
    public IPage<DeviceStatus> getHistory(Page<DeviceStatus> page, Long deviceId,
                                           LocalDateTime startTime, LocalDateTime endTime) {
        return baseMapper.selectHistoryPage(page, deviceId, startTime, endTime);
    }
}
