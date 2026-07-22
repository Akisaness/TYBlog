package com.typroject.tyblogserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.typroject.tyblogapi.dto.CommentDTO;
import com.typroject.tyblogapi.dto.CommentQueryDTO;
import com.typroject.tyblogapi.vo.CommentVO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.service.ICommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final ICommentService commentService;

    @PostMapping
    public Result<Void> create(@RequestBody CommentDTO dto) {
        commentService.create(dto);
        return Result.success();
    }

    @GetMapping("/list/{articleId}")
    public Result<List<CommentVO>> listByArticleId(@PathVariable Long articleId) {
        return Result.success(commentService.listByArticleId(articleId));
    }

    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id, @RequestParam Integer status) {
        commentService.audit(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        commentService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<IPage<CommentVO>> list(CommentQueryDTO query) {
        return Result.success(commentService.list(query));
    }
}