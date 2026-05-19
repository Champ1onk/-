package com.iot.task;

import com.iot.entity.Device;
import com.iot.entity.DeviceStatus;
import com.iot.mapper.DeviceMapper;
import com.iot.mapper.DeviceStatusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
public class DeviceStatusSimulator {

    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private DeviceStatusMapper deviceStatusMapper;

    private final Random random = new Random();

    @Scheduled(fixedRate = 5000)
    public void simulateDeviceStatus() {
        List<Device> devices = deviceMapper.selectList(null);
        for (Device device : devices) {
            try {
                DeviceStatus status = new DeviceStatus();
                status.setDeviceId(device.getId());
                status.setRecordTime(LocalDateTime.now());
                status.setOnlineStatus("online");
                status.setPower(1);

                switch (device.getDeviceType()) {
                    case "传感器":
                        if (device.getDeviceName().contains("温度")) {
                            status.setTemperature(BigDecimal.valueOf(20 + random.nextDouble() * 15));
                            status.setHumidity(BigDecimal.valueOf(40 + random.nextDouble() * 30));
                        } else if (device.getDeviceName().contains("湿度")) {
                            status.setHumidity(BigDecimal.valueOf(40 + random.nextDouble() * 30));
                            status.setTemperature(BigDecimal.valueOf(22 + random.nextDouble() * 8));
                        } else {
                            status.setTemperature(BigDecimal.valueOf(22 + random.nextDouble() * 8));
                            status.setHumidity(BigDecimal.valueOf(45 + random.nextDouble() * 25));
                        }
                        status.setBrightness(500 + random.nextInt(500));
                        break;
                    case "控制器":
                        status.setTemperature(BigDecimal.valueOf(20 + random.nextDouble() * 10));
                        status.setBrightness(200 + random.nextInt(600));
                        break;
                    case "网关":
                        status.setTemperature(BigDecimal.valueOf(25 + random.nextDouble() * 10));
                        status.setHumidity(BigDecimal.valueOf(40 + random.nextDouble() * 20));
                        break;
                    case "摄像头":
                        status.setBrightness(300 + random.nextInt(500));
                        break;
                }

                deviceStatusMapper.insert(status);
            } catch (Exception ignored) {
                // 跳过模拟失败的设备
            }
        }
    }

    @Scheduled(fixedRate = 10000)
    public void updateDeviceOnlineStatus() {
        List<Device> devices = deviceMapper.selectList(null);
        for (Device device : devices) {
            int r = random.nextInt(100);
            if (r < 90) {
                device.setStatus("online");
            } else if (r < 95) {
                device.setStatus("offline");
            } else {
                device.setStatus("abnormal");
            }
            deviceMapper.updateById(device);
        }
    }
}
