package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.typroject.tyblogapi.vo.DashboardVO;
import com.typroject.tyblogapi.vo.ViewTrendVO;
import com.typroject.tyblogcore.util.RedisUtil;
import com.typroject.tyblogserver.entity.Article;
import com.typroject.tyblogserver.entity.Comment;
import com.typroject.tyblogserver.mapper.ArticleMapper;
import com.typroject.tyblogserver.mapper.CategoryMapper;
import com.typroject.tyblogserver.mapper.CommentMapper;
import com.typroject.tyblogserver.mapper.TagMapper;
import com.typroject.tyblogserver.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final CommentMapper commentMapper;
    private final RedisUtil redisUtil;

    @Override
    public DashboardVO getStatistics() {
        DashboardVO vo = new DashboardVO();

        vo.setArticleCount(articleMapper.selectCount(null));
        vo.setCategoryCount(categoryMapper.selectCount(null));
        vo.setTagCount(tagMapper.selectCount(null));
        vo.setCommentCount(commentMapper.selectCount(null));

        // 总浏览量：Redis + 数据库
        Long redisTotalView = redisUtil.getTodayTotalView(); // 这只是今日，需要改
        vo.setViewCount(getTotalViewCount());

        // 今日浏览量
        vo.setTodayViewCount(redisUtil.getTodayTotalView());

        // 今日评论数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LambdaQueryWrapper<Comment> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Comment::getCreateTime, todayStart);
        vo.setTodayCommentCount(commentMapper.selectCount(todayWrapper));

        // 待审核评论数
        LambdaQueryWrapper<Comment> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Comment::getStatus, 0);
        vo.setPendingCommentCount(commentMapper.selectCount(pendingWrapper));

        return vo;
    }
    // 获取总浏览量（Redis + 数据库）
    private Long getTotalViewCount() {
        // 从数据库获取基础值
        Long dbTotal = articleMapper.selectSumViewCount();
        // Redis 增量
        // 这里简化处理，实际需要遍历所有 Redis key
        return dbTotal;
    }

    @Override
    public ViewTrendVO getViewTrend() {
        ViewTrendVO vo = new ViewTrendVO();
        List<String> dates = redisUtil.getLast7Days();
        List<Long> viewCounts = new ArrayList<>();

        for (String date : dates) {
            Long count = redisUtil.getDailyView(date);
            viewCounts.add(count);
        }

        vo.setDates(dates);
        vo.setViewCounts(viewCounts);
        return vo;
    }
}