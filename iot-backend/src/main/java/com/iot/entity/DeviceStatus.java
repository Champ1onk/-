package com.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("device_status")
public class DeviceStatus {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deviceId;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer brightness;
    private Integer power;
    private String onlineStatus;
    private LocalDateTime recordTime;

    @TableField(exist = false)
    private String deviceName;
}
