package com.typroject.tyblogserver.service.impl;

import com.typroject.tyblogserver.entity.User;
import com.typroject.tyblogserver.mapper.UserMapper;
import com.typroject.tyblogserver.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author typroject
 * @since 2026-07-22
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
