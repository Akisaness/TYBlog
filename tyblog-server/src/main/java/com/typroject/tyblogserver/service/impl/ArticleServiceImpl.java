package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.ArticleDTO;
import com.typroject.tyblogapi.dto.ArticleQueryDTO;
import com.typroject.tyblogapi.vo.ArticleVO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogserver.entity.Article;
import com.typroject.tyblogserver.entity.Category;
import com.typroject.tyblogserver.mapper.ArticleMapper;
import com.typroject.tyblogserver.mapper.CategoryMapper;
import com.typroject.tyblogserver.service.IArticleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements IArticleService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public void create(ArticleDTO dto) {
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        article.setId(null);
        article.setViewCount(0);
        save(article);
    }

    @Override
    public void update(ArticleDTO dto) {
        Article article = super.getById(dto.getId());
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }
        //System.out.println("更新前 status: " + article.getStatus() + ", isTop: " + article.getIsTop());
        BeanUtils.copyProperties(dto, article);
        //System.out.println("更新后 status: " + article.getStatus() + ", isTop: " + article.getIsTop());
        //boolean result = updateById(article);
        //System.out.println("更新结果: " + result);
        updateById(article);
    }

    @Override
    public ArticleVO getById(Long id) {
        Article article = super.getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }

        // 浏览量 +1
        article.setViewCount(article.getViewCount() + 1);
        updateById(article);

        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        // 查询分类名称
        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        return vo;
    }

    @Override
    public void deleteById(Long id) {
        Article article = super.getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }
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

        wrapper.orderByDesc(Article::getIsTop, Article::getCreateTime);

        IPage<Article> articlePage = page(page, wrapper);

        // 转换 Article → ArticleVO
        return articlePage.convert(article -> {
            ArticleVO vo = new ArticleVO();
            BeanUtils.copyProperties(article, vo);

            // 查询分类名称
            Category category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }

            return vo;
        });
    }
}