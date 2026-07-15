package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.User;
import com.example.trendytoybackend.mapper.UserMapper;
import com.example.trendytoybackend.service.IUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.Date;

/**
 * 安全权限与用户账户业务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public Object login(User user) {
        String md5Password = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());

        User dbUser = this.getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, user.getUsername())
                .eq(User::getPassword, md5Password)
                .last("LIMIT 1"));

        if (dbUser == null) {
            return "登录失败：账号或密码验证不通过";
        }
        return dbUser;
    }

    @Override
    public Object register(User user) {
        // 校验账号是否已存在
        long count = this.count(Wrappers.<User>lambdaQuery().eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            return "注册失败：该账号已被抢注";
        }

        user.setCreateTime(new Date());
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER"); // 默认注册为普通买家角色
        }

        // 强加密落库
        String md5Password = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());
        user.setPassword(md5Password);
        this.save(user);

        return "注册成功";
    }
}