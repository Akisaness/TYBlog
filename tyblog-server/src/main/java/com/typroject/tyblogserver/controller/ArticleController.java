package com.typroject.tyblogserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.typroject.tyblogapi.dto.ArticleDTO;
import com.typroject.tyblogapi.dto.ArticleQueryDTO;
import com.typroject.tyblogapi.vo.ArticleVO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.service.IArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
@RequiredArgsConstructor
public class ArticleController {

    private final IArticleService articleService;

    @PostMapping
    public Result<Void> create(@RequestBody ArticleDTO dto) {
        articleService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ArticleDTO dto) {
        articleService.update(dto);
        return Result.success();
    }

    @GetMapping("/detail/{id}")  // ← 改成 /article/detail/1
    public Result<ArticleVO> getById(@PathVariable Long id) {
        return Result.success(articleService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        articleService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/list")  // ← /article/list
    public Result<IPage<ArticleVO>> list(ArticleQueryDTO query) {
        return Result.success(articleService.list(query));
    }
}