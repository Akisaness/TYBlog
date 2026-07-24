package com.typroject.tyblogapi.dto;

import lombok.Data;

@Data
public class ArticleQueryDTO {
    private Long categoryId;
    private Integer status;
    private String keyword;
    private Long tagId;           // ← 新增：标签ID筛选
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}