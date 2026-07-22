package com.typroject.tyblogapi.dto;

import lombok.Data;

@Data
public class ArticleQueryDTO {
    private Long categoryId;    // 分类ID
    private Integer status;      // 状态 0-草稿 1-已发布
    private String keyword;      // 关键词（标题搜索）
    private Integer pageNum = 1;  // 页码
    private Integer pageSize = 10; // 每页条数
}