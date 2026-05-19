package com.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.entity.ControlCommand;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ControlCommandMapper extends BaseMapper<ControlCommand> {

    @Select("SELECT cc.*, d.device_name, u.username FROM control_command cc " +
            "LEFT JOIN device d ON cc.device_id = d.id " +
            "LEFT JOIN sys_user u ON cc.user_id = u.id " +
            "ORDER BY cc.send_time DESC")
    IPage<ControlCommand> selectPageWithInfo(Page<ControlCommand> page);

    @Select("SELECT cc.*, d.device_name, u.username FROM control_command cc " +
            "LEFT JOIN device d ON cc.device_id = d.id " +
            "LEFT JOIN sys_user u ON cc.user_id = u.id " +
            "WHERE cc.user_id = #{userId} ORDER BY cc.send_time DESC")
    IPage<ControlCommand> selectPageByUserId(Page<ControlCommand> page, @Param("userId") Long userId);
}
