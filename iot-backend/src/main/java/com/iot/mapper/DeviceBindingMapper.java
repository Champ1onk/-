package com.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.entity.DeviceBinding;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface DeviceBindingMapper extends BaseMapper<DeviceBinding> {

    @Select("SELECT db.*, u.username, d.device_name, d.device_code FROM device_binding db " +
            "LEFT JOIN sys_user u ON db.user_id = u.id " +
            "LEFT JOIN device d ON db.device_id = d.id " +
            "ORDER BY db.apply_time DESC")
    IPage<DeviceBinding> selectPageWithInfo(Page<DeviceBinding> page);

    @Select("SELECT db.*, u.username, d.device_name, d.device_code FROM device_binding db " +
            "LEFT JOIN sys_user u ON db.user_id = u.id " +
            "LEFT JOIN device d ON db.device_id = d.id " +
            "WHERE db.user_id = #{userId} ORDER BY db.apply_time DESC")
    IPage<DeviceBinding> selectPageByUserId(Page<DeviceBinding> page, @Param("userId") Long userId);
}
