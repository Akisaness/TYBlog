package com.typroject.tyblogserver.service;

import com.typroject.tyblogapi.vo.DashboardVO;

import java.util.List;

public interface IDashboardService {
    DashboardVO getStatistics();
    //List<Long> getViewTrend();
}