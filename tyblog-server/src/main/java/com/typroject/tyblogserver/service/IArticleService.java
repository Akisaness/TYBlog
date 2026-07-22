package com.typroject.tyblogserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.typroject.tyblogapi.dto.ArticleDTO;
import com.typroject.tyblogapi.dto.ArticleQueryDTO;
import com.typroject.tyblogapi.vo.ArticleVO;
import com.typroject.tyblogserver.entity.Article;

public interface IArticleService extends IService<Article> {

    void create(ArticleDTO dto);

    void update(ArticleDTO dto);

    ArticleVO getById(Long id);

    void deleteById(Long id);

    IPage<ArticleVO> list(ArticleQueryDTO query);
}