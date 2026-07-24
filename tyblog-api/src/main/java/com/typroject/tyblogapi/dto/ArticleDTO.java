package com.typroject.tyblogapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class ArticleDTO {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String cover;
    private Long categoryId;
    private Integer status;
    private Integer isTop;
    private List<Long> tagIds;  // ← 新增：标签ID列表
}