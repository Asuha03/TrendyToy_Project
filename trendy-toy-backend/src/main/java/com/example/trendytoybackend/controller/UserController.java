package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.User;
import com.example.trendytoybackend.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户权限与认证控制器
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/login")
    public Object login(@RequestBody User user) {
        return userService.login(user);
    }

    @PostMapping("/register")
    public Object register(@RequestBody User user) {
        return userService.register(user);
    }
}