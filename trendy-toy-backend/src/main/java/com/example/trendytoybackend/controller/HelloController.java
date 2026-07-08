package com.example.trendytoybackend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/api/test")
    public String test() {
        return "🚀 潮玩二手平台后端已成功启动，准备接收大数据指令！";
    }
}