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

        // 获取所有文章浏览量 key
        Set<String> keys = redisTemplate.keys("article:view:*");
        if (keys == null || keys.isEmpty()) {
            return;
        }

        for (String key : keys) {
            if (key.contains("today") || key.contains("date")) {
                continue; // 跳过今日和日期 key
            }

            Long articleId = Long.valueOf(key.replace("article:view:", ""));
            String value = redisTemplate.opsForValue().get(key);

            if (value != null) {
                Long viewCount = Long.parseLong(value);
                Article article = new Article();
                article.setId(articleId);
                article.setViewCount(viewCount.intValue());
                articleMapper.updateById(article);
            }
        }

        log.info("浏览量同步完成");
    }

    // 每天凌晨清理今日数据
    @Scheduled(cron = "0 0 0 * * ?")
    public void clearTodayView() {
        log.info("清理今日浏览量数据...");
        redisTemplate.delete("article:view:today");
        log.info("今日浏览量数据清理完成");
    }
}