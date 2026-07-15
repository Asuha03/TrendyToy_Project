package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.LogUserBehavior;
import com.example.trendytoybackend.mapper.LogUserBehaviorMapper;
import com.example.trendytoybackend.service.ILogUserBehaviorService;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 用户全域行为埋点记录业务实现类
 */
@Service
public class LogUserBehaviorServiceImpl extends ServiceImpl<LogUserBehaviorMapper, LogUserBehavior> implements ILogUserBehaviorService {

    @Override
    public String recordBehavior(LogUserBehavior behavior) {
        if (behavior.getBehaviorType() == null) {
            behavior.setBehaviorType(1); // 默认行为设置为 1: 浏览
        }
        behavior.setCreateTime(new Date());
        this.save(behavior);
        return "用户行为记录成功";
    }
}