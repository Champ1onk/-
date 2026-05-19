package com.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.entity.Device;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface DeviceMapper extends BaseMapper<Device> {

    @Select("SELECT d.*, dg.group_name FROM device d LEFT JOIN device_group dg ON d.group_id = dg.id " +
            "WHERE (#{deviceName} IS NULL OR d.device_name LIKE CONCAT('%',#{deviceName},'%')) " +
            "AND (#{deviceType} IS NULL OR d.device_type = #{deviceType}) " +
            "ORDER BY d.create_time DESC")
    IPage<Device> selectPageWithGroup(Page<Device> page,
                                       @Param("deviceName") String deviceName,
                                       @Param("deviceType") String deviceType);
}
