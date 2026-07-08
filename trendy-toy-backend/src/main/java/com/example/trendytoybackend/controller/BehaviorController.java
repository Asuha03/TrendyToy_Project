package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.LogUserBehavior;
import com.example.trendytoybackend.mapper.LogUserBehaviorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/api/behavior")
@CrossOrigin
public class BehaviorController {

    @Autowired
    private LogUserBehaviorMapper behaviorMapper;

    @PostMapping("/record")
    public String recordBehavior(@RequestBody LogUserBehavior behavior) {
        if (behavior.getBehaviorType() == null) {
            // 🌟 修复点 2：改成数字 1 (代表你的 SQL 里的浏览行为)
            behavior.setBehaviorType(1);
        }
        behavior.setCreateTime(new Date());
        behaviorMapper.insert(behavior);
        return "✅ 用户行为记录成功！";
    }
}