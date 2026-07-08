package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.LogUserBehavior;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.mapper.LogUserBehaviorMapper;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/recommend")
@CrossOrigin
public class RecommendController {

    @Autowired
    private LogUserBehaviorMapper behaviorMapper;

    @Autowired
    private ToyItemMapper toyItemMapper;

    // 🌟 核心：实时千人千面推荐接口
    @GetMapping("/user/{userId}")
    public Object getRealTimeRecommendations(@PathVariable Long userId) {
        int recommendSize = 12; // 我们每次推 12 个
        List<ToyItem> resultList = new ArrayList<>();
        List<Long> clickedItemIds = new ArrayList<>();

        // 1. 查出该用户最近的 10 次真实点击记录（实时感知用户意图）
        QueryWrapper<LogUserBehavior> behaviorQuery = new QueryWrapper<>();
        behaviorQuery.eq("user_id", userId)
                .eq("behavior_type", 1)
                .orderByDesc("create_time")
                .last("LIMIT 10");
        List<LogUserBehavior> recentBehaviors = behaviorMapper.selectList(behaviorQuery);

        if (recentBehaviors != null && !recentBehaviors.isEmpty()) {
            // 2. 提取出他最近看过的商品 ID
            clickedItemIds = recentBehaviors.stream()
                    .map(LogUserBehavior::getItemId)
                    .distinct()
                    .collect(Collectors.toList());

            // 3. 查出这些被点击商品属于什么 IP / 品牌
            QueryWrapper<ToyItem> itemQuery = new QueryWrapper<>();
            itemQuery.in("id", clickedItemIds);
            List<ToyItem> clickedItems = toyItemMapper.selectList(itemQuery);

            List<String> favoriteIps = clickedItems.stream()
                    .map(ToyItem::getIpSeries)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (!favoriteIps.isEmpty()) {
                // 4. 核心绝杀：根据他刚刚表现出的偏好，去库里找同 IP 的商品！（必须排除他刚看过的）
                QueryWrapper<ToyItem> recQuery = new QueryWrapper<>();
                recQuery.in("ip_series", favoriteIps)
                        .notIn("id", clickedItemIds)
                        .last("ORDER BY RAND() LIMIT " + recommendSize);
                resultList = toyItemMapper.selectList(recQuery);
            }
        }

        // 5. 冷启动兜底策略：如果新用户一条没点，或者刚才查出的同类商品不够 12 个，用全库随机/热门补齐
        if (resultList.size() < recommendSize) {
            int need = recommendSize - resultList.size();
            QueryWrapper<ToyItem> fallbackQuery = new QueryWrapper<>();

            // 排除掉已经挑出来的，和用户已经看过的，避免重复推荐
            List<Long> excludeIds = new ArrayList<>(clickedItemIds);
            excludeIds.addAll(resultList.stream().map(ToyItem::getId).collect(Collectors.toList()));

            if (!excludeIds.isEmpty()) {
                fallbackQuery.notIn("id", excludeIds);
            }
            fallbackQuery.last("ORDER BY RAND() LIMIT " + need);
            List<ToyItem> fallbackList = toyItemMapper.selectList(fallbackQuery);
            resultList.addAll(fallbackList);
        }

        // 6. 打乱最终结果，让推荐列表显得更自然、不那么死板
        Collections.shuffle(resultList);
        return resultList;
    }
}