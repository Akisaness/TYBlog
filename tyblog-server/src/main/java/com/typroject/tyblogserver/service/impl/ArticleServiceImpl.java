package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.ArticleDTO;
import com.typroject.tyblogapi.dto.ArticleQueryDTO;
import com.typroject.tyblogapi.vo.ArticleVO;
import com.typroject.tyblogapi.vo.TagVO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogcore.util.RedisUtil;
import com.typroject.tyblogserver.entity.Article;
import com.typroject.tyblogserver.entity.ArticleTag;
import com.typroject.tyblogserver.entity.Category;
import com.typroject.tyblogserver.entity.Tag;
import com.typroject.tyblogserver.mapper.ArticleMapper;
import com.typroject.tyblogserver.mapper.ArticleTagMapper;
import com.typroject.tyblogserver.mapper.CategoryMapper;
import com.typroject.tyblogserver.mapper.TagMapper;
import com.typroject.tyblogserver.service.IArticleService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements IArticleService {

    private final CategoryMapper categoryMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;
    private final RedisUtil redisUtil;
    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(CategoryMapper categoryMapper,
                              ArticleTagMapper articleTagMapper,
                              TagMapper tagMapper,
                              RedisUtil redisUtil,
                              ArticleMapper articleMapper) {
        this.categoryMapper = categoryMapper;
        this.articleTagMapper = articleTagMapper;
        this.tagMapper = tagMapper;
        this.redisUtil = redisUtil;
        this.articleMapper = articleMapper;
    }

    @PostConstruct
    public void init() {
        // 启动时将所有文章浏览量加载到 Redis
        List<Article> articles = articleMapper.selectList(null);
        for (Article article : articles) {
            redisUtil.initArticleView(article.getId(), (long) article.getViewCount());
        }
        log.info("加载 {} 篇文章浏览量到 Redis", articles.size());
    }

    @Override
    @Transactional
    public void create(ArticleDTO dto) {
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        article.setId(null);
        article.setViewCount(0);
        save(article);

        // 保存标签关联
        saveArticleTags(article.getId(), dto.getTagIds());
    }

    @Override
    @Transactional
    public void update(ArticleDTO dto) {
        Article article = super.getById(dto.getId());
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, article);
        updateById(article);

        // 更新标签关联：先删除旧关联，再添加新关联
        deleteArticleTags(article.getId());
        saveArticleTags(article.getId(), dto.getTagIds());
    }

    @Override
    public ArticleVO getById(Long id) {
        Article article = super.getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }

        // Redis 浏览量 +1
        redisUtil.incrementArticleView(id);
        redisUtil.incrementTodayView(id);
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        redisUtil.incrementDailyView(id, today);

        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        // 使用 Redis 浏览量（如果 Redis 有值，否则用数据库值）
        Long redisView = redisUtil.getArticleView(id);
        vo.setViewCount(redisView > 0 ? redisView.intValue() : article.getViewCount());

        // 查询分类名称
        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        // 查询关联标签
        vo.setTagList(getArticleTags(article.getId()));

        return vo;
    }

    @Override
    public void deleteById(Long id) {
        Article article = super.getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }
        // 删除标签关联
        deleteArticleTags(id);
        removeById(id);
    }


    @Override
    public IPage<ArticleVO> list(ArticleQueryDTO query) {
        Page<Article> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getDeleted, 0);

        if (query.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, query.getCategoryId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Article::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Article::getTitle, query.getKeyword());
        }

        // ← 新增：按标签筛选
        if (query.getTagId() != null) {
            wrapper.inSql(Article::getId,
                    "SELECT article_id FROM tb_article_tag WHERE tag_id = " + query.getTagId());
        }

        wrapper.orderByDesc(Article::getIsTop, Article::getCreateTime);

        IPage<Article> articlePage = page(page, wrapper);

        return articlePage.convert(article -> {
            ArticleVO vo = new ArticleVO();
            BeanUtils.copyProperties(article, vo);

            Category category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }

            vo.setTagList(getArticleTags(article.getId()));

            return vo;
        });
    }

    // ========== 私有方法 ==========

    private void saveArticleTags(Long articleId, List<Long> tagIds) {
        if (CollectionUtils.isEmpty(tagIds)) {
            return;
        }
        for (Long tagId : tagIds) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tagId);
            articleTagMapper.insert(articleTag);
        }
    }

    private void deleteArticleTags(Long articleId) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, articleId);
        articleTagMapper.delete(wrapper);
    }

    private List<TagVO> getArticleTags(Long articleId) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, articleId);
        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(articleTags)) {
            return null;
        }

        return articleTags.stream().map(at -> {
            Tag tag = tagMapper.selectById(at.getTagId());
            if (tag == null) return null;
            TagVO vo = new TagVO();
            BeanUtils.copyProperties(tag, vo);
            return vo;
        }).filter(t -> t != null).collect(Collectors.toList());
    }
}