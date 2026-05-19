package com.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.entity.DeviceStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

public interface DeviceStatusMapper extends BaseMapper<DeviceStatus> {

    @Select("SELECT ds.*, d.device_name FROM device_status ds LEFT JOIN device d ON ds.device_id = d.id " +
            "WHERE ds.device_id = #{deviceId} " +
            "AND (#{startTime} IS NULL OR ds.record_time >= #{startTime}) " +
            "AND (#{endTime} IS NULL OR ds.record_time <= #{endTime}) " +
            "ORDER BY ds.record_time DESC")
    IPage<DeviceStatus> selectHistoryPage(Page<DeviceStatus> page,
                                          @Param("deviceId") Long deviceId,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);

    @Select("SELECT ds.*, d.device_name FROM device_status ds LEFT JOIN device d ON ds.device_id = d.id " +
            "WHERE ds.device_id = #{deviceId} ORDER BY ds.record_time DESC LIMIT 1")
    DeviceStatus selectLatestByDeviceId(@Param("deviceId") Long deviceId);
}
