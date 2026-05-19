package com.iot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.entity.DeviceBinding;

public interface DeviceBindingService extends IService<DeviceBinding> {
    IPage<DeviceBinding> pageWithInfo(Page<DeviceBinding> page);
    IPage<DeviceBinding> pageByUser(Page<DeviceBinding> page, Long userId);
    DeviceBinding apply(DeviceBinding binding);
    void approve(Long id, Long approverId);
    void reject(Long id, Long approverId);
}
