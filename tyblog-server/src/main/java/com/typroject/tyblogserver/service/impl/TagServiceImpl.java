package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.TagDTO;
import com.typroject.tyblogapi.vo.TagVO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogserver.entity.Tag;
import com.typroject.tyblogserver.mapper.TagMapper;
import com.typroject.tyblogserver.service.ITagService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements ITagService {

    @Override
    public void create(TagDTO dto) {
        Tag tag = new Tag();
        BeanUtils.copyProperties(dto, tag);
        tag.setId(null);
        save(tag);
    }

    @Override
    public void update(TagDTO dto) {
        Tag tag = super.getById(dto.getId());
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, tag);
        updateById(tag);
    }

    @Override
    public List<TagVO> listAll() {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getDeleted, 0);

        List<Tag> list = list(wrapper);
        return list.stream().map(tag -> {
            TagVO vo = new TagVO();
            BeanUtils.copyProperties(tag, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        Tag tag = super.getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        removeById(id);
    }
}