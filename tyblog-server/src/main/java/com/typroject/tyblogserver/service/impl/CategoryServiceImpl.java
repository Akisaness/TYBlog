package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.CategoryDTO;
import com.typroject.tyblogapi.vo.CategoryVO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogserver.entity.Category;
import com.typroject.tyblogserver.mapper.CategoryMapper;
import com.typroject.tyblogserver.service.ICategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    @Override
    public void create(CategoryDTO dto) {
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setId(null);
        save(category);
    }

    @Override
    public void update(CategoryDTO dto) {
        Category category = super.getById(dto.getId());
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, category);
        updateById(category);
    }

    @Override
    public List<CategoryVO> listAll() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getDeleted, 0);
        wrapper.orderByAsc(Category::getSort);

        List<Category> list = list(wrapper);
        return list.stream().map(category -> {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        Category category = super.getById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        removeById(id);
    }
}