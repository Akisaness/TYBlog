package com.typroject.tyblogapi.vo;

import lombok.Data;

@Data
public class DashboardVO {
    private Long articleCount;
    private Long categoryCount;
    private Long tagCount;
    private Long commentCount;
    private Long viewCount;           // 总浏览量
    private Long todayViewCount;      // ← 新增：今日浏览量
    private Long todayCommentCount;
    private Long pendingCommentCount;
}