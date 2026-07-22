package com.typroject.tyblogserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.typroject.tyblogapi.dto.LoginDTO;
import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.ResultCode;
import com.typroject.tyblogserver.entity.User;
import com.typroject.tyblogserver.mapper.UserMapper;
import com.typroject.tyblogserver.service.IUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void register(LoginDTO dto) {
        // 检查用户名是否存在
        User exist = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getUsername());
        user.setRole(1); // 普通用户
        user.setStatus(1);
        save(user);
    }
}