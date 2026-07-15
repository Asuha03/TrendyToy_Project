package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.LogUserBehavior;
import com.example.trendytoybackend.service.ILogUserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户全域行为采集控制器
 */
@RestController
@RequestMapping("/api/behavior")
@CrossOrigin
public class BehaviorController {

    @Autowired
    private ILogUserBehaviorService behaviorService;

    @PostMapping("/record")
    public String recordBehavior(@RequestBody LogUserBehavior behavior) {
        return behaviorService.recordBehavior(behavior);
    }
}