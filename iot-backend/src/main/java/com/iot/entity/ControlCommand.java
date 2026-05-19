package com.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("control_command")
public class ControlCommand {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deviceId;
    private Long userId;
    private String commandType;
    private String commandParam;
    private String commandValue;
    private String status;
    private LocalDateTime sendTime;
    private LocalDateTime completeTime;

    @TableField(exist = false)
    private String deviceName;
    @TableField(exist = false)
    private String username;
}
