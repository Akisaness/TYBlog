package com.typroject.tyblogserver.mapper;

import com.typroject.tyblogserver.entity.Article;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

public interface ArticleMapper extends BaseMapper<Article> {

    @Select("SELECT COALESCE(SUM(view_count), 0) FROM tb_article WHERE deleted = 0")
    Long selectSumViewCount();
}