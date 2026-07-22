package com.typroject.tyblogserver.controller;

import com.typroject.tyblogapi.dto.CategoryDTO;
import com.typroject.tyblogapi.vo.CategoryVO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.service.ICategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryService categoryService;

    @PostMapping
    public Result<Void> create(@RequestBody CategoryDTO dto) {
        categoryService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody CategoryDTO dto) {
        categoryService.update(dto);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<CategoryVO>> listAll() {
        return Result.success(categoryService.listAll());
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        categoryService.deleteById(id);
        return Result.success();
    }
}