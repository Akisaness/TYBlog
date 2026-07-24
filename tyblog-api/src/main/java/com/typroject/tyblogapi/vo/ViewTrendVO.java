package com.typroject.tyblogapi.vo;

import lombok.Data;
import java.util.List;

@Data
public class ViewTrendVO {
    private List<String> dates;      // 日期列表
    private List<Long> viewCounts;   // 每日浏览量
    private List<Long> articleCounts; // 每日文章数（可选）
    private List<Long> commentCounts; // 每日评论数（可选）
}