package com.iot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.BusinessException;
import com.iot.entity.Device;
import com.iot.mapper.DeviceMapper;
import com.iot.service.DeviceService;
import org.springframework.stereotype.Service;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Override
    public IPage<Device> pageWithGroup(Page<Device> page, String deviceName, String deviceType) {
        return baseMapper.selectPageWithGroup(page, deviceName, deviceType);
    }

    @Override
    public void addDevice(Device device) {
        Device exist = getOne(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceCode, device.getDeviceCode()));
        if (exist != null) {
            throw new BusinessException("设备编号已存在");
        }
        device.setStatus("offline");
        save(device);
    }

    @Override
    public void updateDevice(Device device) {
        Device exist = getById(device.getId());
        if (exist == null) {
            throw new BusinessException("设备不存在");
        }
        updateById(device);
    }
}
