package com.typroject.tyblogserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.typroject.tyblogapi.dto.LoginDTO;
import com.typroject.tyblogserver.entity.User;

public interface IUserService extends IService<User> {
    void register(LoginDTO dto);
}