package com.typroject.tyblogapi.dto;

import lombok.Data;

@Data
public class CommentDTO {
    private Long id;
    private Long articleId;
    private Long parentId;    // 父评论ID，0为顶级评论
    private String nickname;
    private String email;
    private String content;
}