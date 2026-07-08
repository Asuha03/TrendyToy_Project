package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.User;
import com.example.trendytoybackend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

// 🌟 核心修复：引入 Date 类，解决 new Date() 报错！
import java.util.Date;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // 1. 登录接口
    @PostMapping("/login")
    public Object login(@RequestBody User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername())
                .eq("password", user.getPassword())
                .last("LIMIT 1");

        User dbUser = userMapper.selectOne(queryWrapper);
        if (dbUser == null) {
            return "登录失败：账号或密码错误！";
        }
        return dbUser;
    }

    // 2. 真实注册接口
    @PostMapping("/register")
    public Object register(@RequestBody User user) {
        // 检查账号是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            return "注册失败：该账号已被抢注！";
        }

        // 🌟 设置默认参数并存入数据库 (现在 new Date() 不会报错了)
        user.setCreateTime(new Date());
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER"); // 默认买家
        }
        userMapper.insert(user);

        return "✅ 注册成功！欢迎加入 TrendyToy！";
    }
}