package com.typroject.tyblogapi.dto;

import lombok.Data;

@Data
public class ArticleDTO {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String cover;
    private Long categoryId;
    private Integer status;  // 0-草稿 1-已发布
    private Integer isTop;     // 0-否 1-是
}