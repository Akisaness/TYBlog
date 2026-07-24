package com.typroject.tyblogcore.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, String> redisTemplate;

    // 文章总浏览量 +1
    public void incrementArticleView(Long articleId) {
        String key = "article:view:" + articleId;
        redisTemplate.opsForValue().increment(key);
    }

    // 获取文章总浏览量
    public Long getArticleView(Long articleId) {
        String key = "article:view:" + articleId;
        String value = redisTemplate.opsForValue().get(key);
        return value == null ? 0L : Long.parseLong(value);
    }

    // 今日浏览量 +1
    public void incrementTodayView(Long articleId) {
        String key = "article:view:today";
        redisTemplate.opsForHash().increment(key, String.valueOf(articleId), 1);
    }

    // 获取今日总浏览量
    public Long getTodayTotalView() {
        String key = "article:view:today";
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        return entries.values().stream()
                .mapToLong(v -> Long.parseLong((String) v))
                .sum();
    }

    // 记录到每日历史
    public void incrementDailyView(Long articleId, String date) {
        String key = "article:view:date:" + date;
        redisTemplate.opsForHash().increment(key, String.valueOf(articleId), 1);
    }

    // 获取指定日期浏览量
    public Long getDailyView(String date) {
        String key = "article:view:date:" + date;
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        return entries.values().stream()
                .mapToLong(v -> Long.parseLong((String) v))
                .sum();
    }

    // 设置过期时间（每日数据保留30天）
    public void expireDailyView(String date, long days) {
        String key = "article:view:date:" + date;
        redisTemplate.expire(key, days, TimeUnit.DAYS);
    }

    // 获取指定日期各文章的浏览量
    public Map<Object, Object> getDailyArticleViews(String date) {
        String key = "article:view:date:" + date;
        return redisTemplate.opsForHash().entries(key);
    }

    // 获取近7天日期列表
    public List<String> getLast7Days() {
        List<String> days = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            days.add(today.minusDays(i).format(DateTimeFormatter.ISO_DATE));
        }
        return days;
    }

    // 获取文章今日浏览量（从 article:view:today）
    public Long getTodayArticleView(Long articleId) {
        String key = "article:view:today";
        Object value = redisTemplate.opsForHash().get(key, String.valueOf(articleId));
        return value == null ? 0L : Long.parseLong((String) value);
    }

    // 清空文章今日浏览量
    public void clearTodayArticleView(Long articleId) {
        String key = "article:view:today";
        redisTemplate.opsForHash().delete(key, String.valueOf(articleId));
    }

    // 初始化文章累计浏览量（启动时从数据库加载）
    public void initArticleView(Long articleId, Long viewCount) {
        String key = "article:view:" + articleId;
        redisTemplate.opsForValue().set(key, String.valueOf(viewCount));
    }
}