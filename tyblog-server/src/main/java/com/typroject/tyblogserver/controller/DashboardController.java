package com.typroject.tyblogserver.controller;

import com.typroject.tyblogapi.vo.DashboardVO;
import com.typroject.tyblogapi.vo.ViewTrendVO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    @GetMapping("/statistics")
    public Result<DashboardVO> getStatistics() {
        return Result.success(dashboardService.getStatistics());
    }

    @GetMapping("/trend")
    public Result<ViewTrendVO> getViewTrend() {
        return Result.success(dashboardService.getViewTrend());
    }
}