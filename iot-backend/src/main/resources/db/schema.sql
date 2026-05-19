-- 物联网设备管理系统 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS iot_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iot_db;

-- 1. 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: admin/user',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 设备分组表
DROP TABLE IF EXISTS `device_group`;
CREATE TABLE `device_group` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分组ID',
    `group_name` VARCHAR(50) NOT NULL COMMENT '分组名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '分组描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分组表';

-- 3. 设备表
DROP TABLE IF EXISTS `device`;
CREATE TABLE `device` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
    `device_code` VARCHAR(50) NOT NULL COMMENT '设备编号',
    `device_type` VARCHAR(30) NOT NULL COMMENT '设备类型: 传感器/控制器/网关/摄像头',
    `group_id` BIGINT DEFAULT NULL COMMENT '分组ID',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '设备描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'offline' COMMENT '状态: online/offline/abnormal',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_code` (`device_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- 4. 设备状态/历史数据表
DROP TABLE IF EXISTS `device_status`;
CREATE TABLE `device_status` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `device_id` BIGINT NOT NULL COMMENT '设备ID',
    `temperature` DECIMAL(5,2) DEFAULT NULL COMMENT '温度(℃)',
    `humidity` DECIMAL(5,2) DEFAULT NULL COMMENT '湿度(%)',
    `brightness` INT DEFAULT NULL COMMENT '亮度(lux)',
    `power` TINYINT DEFAULT NULL COMMENT '电源状态: 1开 0关',
    `online_status` VARCHAR(20) NOT NULL DEFAULT 'offline' COMMENT '在线状态',
    `record_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    PRIMARY KEY (`id`),
    KEY `idx_device_time` (`device_id`, `record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备状态表';

-- 5. 控制指令表
DROP TABLE IF EXISTS `control_command`;
CREATE TABLE `control_command` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '指令ID',
    `device_id` BIGINT NOT NULL COMMENT '设备ID',
    `user_id` BIGINT NOT NULL COMMENT '下发用户ID',
    `command_type` VARCHAR(30) NOT NULL COMMENT '指令类型: power_on/power_off/adjust',
    `command_param` VARCHAR(30) DEFAULT NULL COMMENT '调节参数: temperature/humidity/brightness',
    `command_value` VARCHAR(50) DEFAULT NULL COMMENT '指令值',
    `status` VARCHAR(20) NOT NULL DEFAULT 'sent' COMMENT '状态: sent/success/failed',
    `send_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (`id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='控制指令表';

-- 6. 设备绑定表
DROP TABLE IF EXISTS `device_binding`;
CREATE TABLE `device_binding` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `device_id` BIGINT NOT NULL COMMENT '设备ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态: pending/approved/rejected',
    `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `approve_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `approver_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备绑定表';

-- ========== 初始化数据 ==========

-- 管理员账号: admin / admin123
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `phone`, `email`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin', '13800000001', 'admin@iot.com'),
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'user', '13800000002', 'zhangsan@iot.com'),
('lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'user', '13800000003', 'lisi@iot.com');

-- 设备分组
INSERT INTO `device_group` (`group_name`, `description`) VALUES
('生产车间A区', '生产车间A区设备组'),
('生产车间B区', '生产车间B区设备组'),
('仓库监控区', '仓库监控设备组'),
('办公区', '办公区环境设备组');

-- 设备 (12台)
INSERT INTO `device` (`device_name`, `device_code`, `device_type`, `group_id`, `location`, `description`, `status`) VALUES
('温度传感器A1', 'TEMP-A-001', '传感器', 1, '生产车间A区-西墙', '高精度温度传感器', 'online'),
('湿度传感器A1', 'HUM-A-001', '传感器', 1, '生产车间A区-东墙', '工业湿度传感器', 'online'),
('温度传感器B1', 'TEMP-B-001', '传感器', 2, '生产车间B区-北墙', '高精度温度传感器', 'online'),
('湿度传感器B1', 'HUM-B-001', '传感器', 2, '生产车间B区-南墙', '工业湿度传感器', 'online'),
('智能照明控制器1', 'LIGHT-001', '控制器', 3, '仓库A区', '智能照明控制模块', 'online'),
('智能照明控制器2', 'LIGHT-002', '控制器', 3, '仓库B区', '智能照明控制模块', 'offline'),
('主网关设备', 'GW-MAIN-001', '网关', 1, '机房', '核心网关设备', 'online'),
('备网关设备', 'GW-BAK-001', '网关', 2, '机房', '备用网关设备', 'online'),
('监控摄像头1', 'CAM-001', '摄像头', 3, '仓库入口', '高清监控摄像头', 'online'),
('监控摄像头2', 'CAM-002', '摄像头', 3, '仓库出口', '高清监控摄像头', 'abnormal'),
('环境监测仪1', 'ENV-001', '传感器', 4, '办公区大厅', '综合环境监测仪', 'online'),
('智能空调控制器', 'AC-CTL-001', '控制器', 4, '办公区', '空调智能控制器', 'online');

-- 设备状态初始数据 (模拟最近24小时的数据)
INSERT INTO `device_status` (`device_id`, `temperature`, `humidity`, `brightness`, `power`, `online_status`, `record_time`) VALUES
(1, 24.5, 55.0, 800, 1, 'online', DATE_SUB(NOW(), INTERVAL 23 HOUR)),
(1, 24.8, 54.5, 820, 1, 'online', DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(1, 25.1, 53.8, 810, 1, 'online', DATE_SUB(NOW(), INTERVAL 17 HOUR)),
(1, 25.3, 53.2, 805, 1, 'online', DATE_SUB(NOW(), INTERVAL 14 HOUR)),
(1, 25.0, 54.0, 815, 1, 'online', DATE_SUB(NOW(), INTERVAL 11 HOUR)),
(1, 24.7, 54.8, 820, 1, 'online', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(1, 24.9, 55.2, 800, 1, 'online', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1, 25.2, 54.3, 790, 1, 'online', NOW()),
(2, NULL, 62.5, NULL, 1, 'online', DATE_SUB(NOW(), INTERVAL 12 HOUR)),
(2, NULL, 63.0, NULL, 1, 'online', NOW()),
(5, NULL, NULL, 350, 1, 'online', DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(5, NULL, NULL, 400, 1, 'online', NOW()),
(7, 28.0, 45.0, NULL, 1, 'online', DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(7, 27.8, 45.5, NULL, 1, 'online', NOW()),
(12, 22.0, 50.0, NULL, 1, 'online', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(12, 22.5, 49.5, NULL, 1, 'online', NOW());

-- 用户绑定设备 (zhangsan已绑定部分设备)
INSERT INTO `device_binding` (`user_id`, `device_id`, `status`, `apply_time`, `approve_time`, `approver_id`) VALUES
(2, 1, 'approved', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), 1),
(2, 5, 'approved', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 1),
(2, 7, 'approved', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 1),
(3, 9, 'pending', NOW(), NULL, NULL);
