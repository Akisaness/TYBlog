package com.typroject.tyblogserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.typroject.tyblogapi.dto.CommentDTO;
import com.typroject.tyblogapi.dto.CommentQueryDTO;
import com.typroject.tyblogapi.vo.CommentVO;
import com.typroject.tyblogserver.entity.Comment;

import java.util.List;

public interface ICommentService extends IService<Comment> {

    void create(CommentDTO dto);

    List<CommentVO> listByArticleId(Long articleId);

    void audit(Long id, Integer status);  // 审核

    void deleteById(Long id);

    IPage<CommentVO> list(CommentQueryDTO query);
}