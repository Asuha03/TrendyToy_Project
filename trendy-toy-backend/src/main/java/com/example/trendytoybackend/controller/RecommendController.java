package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.service.IRecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 协同过滤算法推荐控制器
 */
@RestController
@RequestMapping("/api/recommend")
@CrossOrigin
public class RecommendController {

    @Autowired
    private IRecommendService recommendService;

    @GetMapping("/user/{userId}")
    public Object getRealTimeRecommendations(@PathVariable Long userId) {
        return recommendService.getRealTimeRecommendations(userId);
    }
}