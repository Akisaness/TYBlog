package com.typroject.tyblogserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.typroject.tyblogapi.dto.TagDTO;
import com.typroject.tyblogapi.vo.TagVO;
import com.typroject.tyblogserver.entity.Tag;

import java.util.List;

public interface ITagService extends IService<Tag> {

    void create(TagDTO dto);

    void update(TagDTO dto);

    List<TagVO> listAll();

    void deleteById(Long id);
}