package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.trendytoybackend.dto.RecommendVO;
import com.example.trendytoybackend.entity.LogUserBehavior;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.mapper.LogUserBehaviorMapper;
import com.example.trendytoybackend.mapper.RecommendMapper;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import com.example.trendytoybackend.service.IRecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 混合级协同过滤推荐系统算法引擎实现
 * 采用 协同过滤召回 -> 用户实时行为特征关联召回 -> 全域热门随机兜底 的三级退避（Fallback）机制
 */
@Service
public class RecommendServiceImpl implements IRecommendService {

    @Autowired
    private LogUserBehaviorMapper behaviorMapper;

    @Autowired
    private ToyItemMapper toyItemMapper;

    @Autowired
    private RecommendMapper recommendMapper;

    @Override
    public Object getRealTimeRecommendations(Long userId) {
        int recommendSize = 12;
        List<ToyItem> resultList = new ArrayList<>();
        List<Long> excludeIds = new ArrayList<>();

        // 🌟 第一级：召回离线协同过滤（CF）算法跑出的推荐列表
        List<RecommendVO> cfResults = recommendMapper.getRecommendListByUserId(userId);

        if (cfResults != null && !cfResults.isEmpty()) {
            if (cfResults.size() > recommendSize) {
                cfResults = cfResults.subList(0, recommendSize);
            }
            List<Long> cfItemIds = cfResults.stream().map(RecommendVO::getItemId).collect(Collectors.toList());

            // 批量查询协同过滤推荐的商品详情，彻底杜绝 N+1 次循环查询
            resultList = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery()
                    .in(ToyItem::getId, cfItemIds)
                    .eq(ToyItem::getStatus, 1));

            excludeIds.addAll(resultList.stream().map(ToyItem::getId).collect(Collectors.toList()));
        }

        // 🌟 第二级：若 CF 召回池数据不足，触发实时行为重构召回
        if (resultList.size() < recommendSize) {
            int need = recommendSize - resultList.size();

            // 提取用户最近 10 次的有效浏览记录 (behavior_type = 1)
            List<LogUserBehavior> recentBehaviors = behaviorMapper.selectList(Wrappers.<LogUserBehavior>lambdaQuery()
                    .eq(LogUserBehavior::getUserId, userId)
                    .eq(LogUserBehavior::getBehaviorType, 1)
                    .orderByDesc(LogUserBehavior::getCreateTime)
                    .last("LIMIT 10"));

            if (recentBehaviors != null && !recentBehaviors.isEmpty()) {
                List<Long> clickedItemIds = recentBehaviors.stream()
                        .map(LogUserBehavior::getItemId)
                        .distinct()
                        .collect(Collectors.toList());
                excludeIds.addAll(clickedItemIds);

                // 批量拉取已点击商品，定位用户最近偏好的 IP 系列特征
                List<ToyItem> clickedItems = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery()
                        .in(ToyItem::getId, clickedItemIds));

                List<String> favoriteIps = clickedItems.stream()
                        .map(ToyItem::getIpSeries)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList());

                if (!favoriteIps.isEmpty()) {
                    // 召回同偏好 IP 下的其它热门商品（排除已推荐和已点击的商品），ORDER BY RAND() 引入探索性
                    List<ToyItem> ruleBasedList = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery()
                            .in(ToyItem::getIpSeries, favoriteIps)
                            .eq(ToyItem::getStatus, 1)
                            .notIn(!excludeIds.isEmpty(), ToyItem::getId, excludeIds)
                            .last("ORDER BY RAND() LIMIT " + need));

                    resultList.addAll(ruleBasedList);
                    excludeIds.addAll(ruleBasedList.stream().map(ToyItem::getId).collect(Collectors.toList()));
                }
            }
        }

        // 🌟 第三级：最终防线，若推荐池依然不饱和，采用全平台随机热门商品填充兜底
        if (resultList.size() < recommendSize) {
            int finalNeed = recommendSize - resultList.size();
            List<ToyItem> fallbackList = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery()
                    .eq(ToyItem::getStatus, 1)
                    .notIn(!excludeIds.isEmpty(), ToyItem::getId, excludeIds)
                    .last("ORDER BY RAND() LIMIT " + finalNeed));
            resultList.addAll(fallbackList);
        }

        // 引入洗牌算法打乱队列顺序，保证前台 UI 的呈现具备高度的动态新鲜感
        Collections.shuffle(resultList);
        return resultList;
    }
}