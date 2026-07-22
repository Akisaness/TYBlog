package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.CommentDTO;
import com.typroject.tyblogapi.dto.CommentQueryDTO;
import com.typroject.tyblogapi.vo.CommentVO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogserver.entity.Comment;
import com.typroject.tyblogserver.mapper.CommentMapper;
import com.typroject.tyblogserver.service.ICommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Override
    public void create(CommentDTO dto) {
        Comment comment = new Comment();
        BeanUtils.copyProperties(dto, comment);
        comment.setId(null);
        comment.setStatus(1); // 默认直接显示

        // 敏感词检查，包含敏感词则标记为待审核
        if (containsSensitiveWords(dto.getContent())) {
            comment.setStatus(0);
        }

        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        save(comment);
    }

    // 简单敏感词检查
    private boolean containsSensitiveWords(String content) {
        if (content == null) return false;
        String[] sensitiveWords = {"垃圾", "广告", "色情", "反动", "赌博", "诈骗"};
        for (String word : sensitiveWords) {
            if (content.contains(word)) return true;
        }
        return false;
    }

    @Override
    public List<CommentVO> listByArticleId(Long articleId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId);
        wrapper.eq(Comment::getStatus, 1);  // 只查已通过
        wrapper.eq(Comment::getDeleted, 0);
        wrapper.orderByDesc(Comment::getCreateTime);

        List<Comment> list = list(wrapper);

        // 转为 VO
        List<CommentVO> voList = list.stream().map(comment -> {
            CommentVO vo = new CommentVO();
            BeanUtils.copyProperties(comment, vo);
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构
        return buildTree(voList);
    }

    private List<CommentVO> buildTree(List<CommentVO> voList) {
        Map<Long, CommentVO> map = voList.stream().collect(Collectors.toMap(CommentVO::getId, v -> v));
        List<CommentVO> rootList = new ArrayList<>();

        for (CommentVO vo : voList) {
            if (vo.getParentId() == 0) {
                rootList.add(vo);
            } else {
                CommentVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(vo);
                }
            }
        }

        return rootList;
    }

    @Override
    public void audit(Long id, Integer status) {
        Comment comment = super.getById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        comment.setStatus(status);
        updateById(comment);
    }

    @Override
    public void deleteById(Long id) {
        Comment comment = super.getById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        removeById(id);
    }

    @Override
    public IPage<CommentVO> list(CommentQueryDTO query) {
        Page<Comment> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getDeleted, 0);

        if (query.getArticleId() != null) {
            wrapper.eq(Comment::getArticleId, query.getArticleId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Comment::getStatus, query.getStatus());
        }

        wrapper.orderByDesc(Comment::getCreateTime);

        IPage<Comment> commentPage = page(page, wrapper);

        return commentPage.convert(comment -> {
            CommentVO vo = new CommentVO();
            BeanUtils.copyProperties(comment, vo);
            return vo;
        });
    }
}