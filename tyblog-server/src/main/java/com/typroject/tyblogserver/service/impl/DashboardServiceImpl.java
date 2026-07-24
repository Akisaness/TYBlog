package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.typroject.tyblogapi.vo.DashboardVO;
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

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final CommentMapper commentMapper;

    @Override
    public DashboardVO getStatistics() {
        DashboardVO vo = new DashboardVO();

        // 文章总数
        vo.setArticleCount(articleMapper.selectCount(null));

        // 分类总数
        vo.setCategoryCount(categoryMapper.selectCount(null));

        // 标签总数
        vo.setTagCount(tagMapper.selectCount(null));

        // 评论总数
        vo.setCommentCount(commentMapper.selectCount(null));

        // 总浏览量
        vo.setViewCount(articleMapper.selectSumViewCount());

        // ← 新增：今日浏览量（这里简化处理，实际应该用独立表记录每日浏览）
        // 由于当前没有浏览记录表，先用文章创建时间估算，或保持为0
        // 建议后续增加 tb_view_log 表记录每次浏览
        vo.setTodayViewCount(0L);  // 暂时为0，后续实现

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
}