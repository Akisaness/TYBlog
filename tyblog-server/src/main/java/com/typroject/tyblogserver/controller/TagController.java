package com.typroject.tyblogserver.controller;

import com.typroject.tyblogapi.dto.TagDTO;
import com.typroject.tyblogapi.vo.TagVO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.service.ITagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tag")
@RequiredArgsConstructor
public class TagController {

    private final ITagService tagService;

    @PostMapping
    public Result<Void> create(@RequestBody TagDTO dto) {
        tagService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody TagDTO dto) {
        tagService.update(dto);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<TagVO>> listAll() {
        return Result.success(tagService.listAll());
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        tagService.deleteById(id);
        return Result.success();
    }
}