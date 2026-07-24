package com.typroject.tyblogserver.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.typroject.tyblogcore.util.RedisUtil;
import com.typroject.tyblogserver.entity.Article;
import com.typroject.tyblogserver.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ViewSyncJob {

    private final RedisTemplate<String, String> redisTemplate;
    private final ArticleMapper articleMapper;
    private final RedisUtil redisUtil;

    // 每小时同步一次
    @Scheduled(cron = "0 0 * * * ?")
    public void syncViewCount() {
        log.info("开始同步浏览量到数据库...");

        // 获取今日所有文章的增量
        String todayKey = "article:view:today";
        Map<Object, Object> todayViews = redisTemplate.opsForHash().entries(todayKey);

        for (Map.Entry<Object, Object> entry : todayViews.entrySet()) {
            Long articleId = Long.valueOf((String) entry.getKey());
            Long increment = Long.parseLong((String) entry.getValue());

            // 数据库累加
            Article article = articleMapper.selectById(articleId);
            if (article != null) {
                article.setViewCount(article.getViewCount() + increment.intValue());
                articleMapper.updateById(article);
                log.info("文章 {} 浏览量 +{}，当前 {}", articleId, increment, article.getViewCount());
            }
        }

        // 清空今日数据
        redisTemplate.delete(todayKey);
        log.info("浏览量同步完成，共同步 {} 条", todayViews.size());
    }

    // 每天凌晨清理今日数据
    @Scheduled(cron = "0 0 0 * * ?")
    public void clearTodayView() {
        log.info("清理今日浏览量数据...");
        redisTemplate.delete("article:view:today");
        log.info("今日浏览量数据清理完成");
    }
}