package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.LogUserBehavior;

/**
 * 用户全域行为埋点采集业务接口
 */
public interface ILogUserBehaviorService extends IService<LogUserBehavior> {

    /**
     * 实时采集并异步/同步记录用户的各种动作行为
     */
    String recordBehavior(LogUserBehavior behavior);
}