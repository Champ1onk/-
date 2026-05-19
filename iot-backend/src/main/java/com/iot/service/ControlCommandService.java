package com.iot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.entity.ControlCommand;

public interface ControlCommandService extends IService<ControlCommand> {
    ControlCommand sendCommand(ControlCommand command);
    IPage<ControlCommand> pageWithInfo(Page<ControlCommand> page);
    IPage<ControlCommand> pageByUser(Page<ControlCommand> page, Long userId);
}
