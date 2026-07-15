package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.trendytoybackend.entity.User;
import com.example.trendytoybackend.service.IAdminService;
import com.example.trendytoybackend.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 后台大屏数据与全域画像控制器
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private IAdminService adminService;

    @Autowired
    private IUserService userService;

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        return adminService.getDashboardStats();
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        // 🌟 升级：采用 Lambda 表达式构建查询，消灭魔法字符串，提升类型安全性
        return userService.list(Wrappers.<User>lambdaQuery()
                .eq(User::getRole, "USER")
                .select(User::getId, User::getUsername)
                .orderByDesc(User::getCreateTime)
                .last("LIMIT 300"));
    }

    @GetMapping("/persona/{userId}")
    public Map<String, Object> getUserPersona(@PathVariable Long userId) {
        return adminService.getUserPersona(userId);
    }
}