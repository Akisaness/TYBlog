package com.typroject.tyblogapi.dto;

import lombok.Data;

@Data
public class CommentQueryDTO {
    private Long articleId;
    private Integer status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}