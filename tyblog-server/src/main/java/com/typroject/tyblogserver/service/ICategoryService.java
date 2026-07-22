package com.typroject.tyblogserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.typroject.tyblogapi.dto.CategoryDTO;
import com.typroject.tyblogapi.vo.CategoryVO;
import com.typroject.tyblogserver.entity.Category;

import java.util.List;

public interface ICategoryService extends IService<Category> {

    void create(CategoryDTO dto);

    void update(CategoryDTO dto);

    List<CategoryVO> listAll();

    void deleteById(Long id);
}