package com.typroject.tyblogapi.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long articleId;
    private Long parentId;
    private String nickname;
    private String email;
    private String content;
    private Integer status;
    private LocalDateTime createTime;
    private List<CommentVO> children;  // 子评论
}