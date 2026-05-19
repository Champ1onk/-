package com.iot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.entity.DeviceGroup;
import com.iot.mapper.DeviceGroupMapper;
import com.iot.service.DeviceGroupService;
import org.springframework.stereotype.Service;

@Service
public class DeviceGroupServiceImpl extends ServiceImpl<DeviceGroupMapper, DeviceGroup> implements DeviceGroupService {
}
