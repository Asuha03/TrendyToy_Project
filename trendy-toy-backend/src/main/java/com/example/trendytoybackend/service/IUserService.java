package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.User;

/**
 * 用户权限体系及账户业务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 账户密码统一验证登录
     */
    Object login(User user);

    /**
     * 新增账户并初始化偏好注册
     */
    Object register(User user);
}