package com.iot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.entity.Device;

public interface DeviceService extends IService<Device> {
    IPage<Device> pageWithGroup(Page<Device> page, String deviceName, String deviceType);
    void addDevice(Device device);
    void updateDevice(Device device);
}
