package com.iot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iot.entity.Device;
import com.iot.entity.DeviceStatus;
import com.iot.mapper.DeviceMapper;
import com.iot.mapper.DeviceStatusMapper;
import com.iot.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private DeviceStatusMapper deviceStatusMapper;

    @Override
    public Map<String, Object> getDashboardData() {
        List<Device> devices = deviceMapper.selectList(null);
        List<DeviceStatus> statuses = deviceStatusMapper.selectList(null);

        int totalDevices = devices.size();
        long onlineCount = devices.stream().filter(d -> "online".equals(d.getStatus())).count();
        long offlineCount = devices.stream().filter(d -> "offline".equals(d.getStatus())).count();
        long abnormalCount = devices.stream().filter(d -> "abnormal".equals(d.getStatus())).count();

        // 设备类型分布
        Map<String, Long> typeDistribution = devices.stream()
                .collect(Collectors.groupingBy(Device::getDeviceType, Collectors.counting()));

        List<Map<String, Object>> typeData = new ArrayList<>();
        for (Map.Entry<String, Long> entry : typeDistribution.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            typeData.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalDevices", totalDevices);
        result.put("onlineCount", onlineCount);
        result.put("offlineCount", offlineCount);
        result.put("abnormalCount", abnormalCount);
        result.put("typeDistribution", typeData);
        return result;
    }
}
