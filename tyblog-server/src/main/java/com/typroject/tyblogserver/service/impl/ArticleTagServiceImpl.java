package com.typroject.tyblogserver.service.impl;

import com.typroject.tyblogserver.entity.ArticleTag;
import com.typroject.tyblogserver.mapper.ArticleTagMapper;
import com.typroject.tyblogserver.service.IArticleTagService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 文章标签关联表 服务实现类
 * </p>
 *
 * @author typroject
 * @since 2026-07-22
 */
@Service
public class ArticleTagServiceImpl extends ServiceImpl<ArticleTagMapper, ArticleTag> implements IArticleTagService {

}
