package com.example.trendytoybackend.service;

/**
 * 实时推荐算法调度中心接口
 */
public interface IRecommendService {

    /**
     * 基于协同过滤召回与规则退避机制，实时计算用户的推荐队列
     */
    Object getRealTimeRecommendations(Long userId);
}