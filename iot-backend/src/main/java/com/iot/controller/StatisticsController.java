package com.iot.controller;

import com.iot.common.RequireRole;
import com.iot.common.Result;
import com.iot.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    @RequireRole
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statisticsService.getDashboardData());
    }
}
