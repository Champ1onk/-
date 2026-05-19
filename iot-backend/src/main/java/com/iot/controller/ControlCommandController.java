package com.iot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.Result;
import com.iot.entity.ControlCommand;
import com.iot.service.ControlCommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/commands")
public class ControlCommandController {

    @Autowired
    private ControlCommandService commandService;

    @PostMapping
    public Result<ControlCommand> send(@RequestBody ControlCommand command, HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        command.setUserId(Long.valueOf(userId));
        return Result.ok(commandService.sendCommand(command));
    }

    @GetMapping
    public Result<IPage<ControlCommand>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               HttpServletRequest request) {
        Page<ControlCommand> page = new Page<>(pageNum, pageSize);
        String role = request.getHeader("X-User-Role");
        String userId = request.getHeader("X-User-Id");
        if ("admin".equals(role)) {
            return Result.ok(commandService.pageWithInfo(page));
        }
        return Result.ok(commandService.pageByUser(page, Long.valueOf(userId)));
    }

    @GetMapping("/{id}")
    public Result<ControlCommand> getById(@PathVariable Long id) {
        return Result.ok(commandService.getById(id));
    }
}
