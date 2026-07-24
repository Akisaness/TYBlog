package com.typroject.tyblogserver.service;

import com.typroject.tyblogapi.vo.DashboardVO;
import com.typroject.tyblogapi.vo.ViewTrendVO;

import java.util.List;

public interface IDashboardService {
    DashboardVO getStatistics();
    ViewTrendVO getViewTrend();
}