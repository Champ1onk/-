package com.iot.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.entity.ControlCommand;
import com.iot.mapper.ControlCommandMapper;
import com.iot.service.ControlCommandService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ControlCommandServiceImpl extends ServiceImpl<ControlCommandMapper, ControlCommand> implements ControlCommandService {

    @Override
    public ControlCommand sendCommand(ControlCommand command) {
        command.setStatus("success");
        command.setCompleteTime(LocalDateTime.now());
        save(command);
        return command;
    }

    @Override
    public IPage<ControlCommand> pageWithInfo(Page<ControlCommand> page) {
        return baseMapper.selectPageWithInfo(page);
    }

    @Override
    public IPage<ControlCommand> pageByUser(Page<ControlCommand> page, Long userId) {
        return baseMapper.selectPageByUserId(page, userId);
    }
}
