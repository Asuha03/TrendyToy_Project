package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.trendytoybackend.entity.*;
import com.example.trendytoybackend.mapper.*;
import com.example.trendytoybackend.service.IAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 运营大屏统计与全域画像业务实现类
 */
@Service
public class AdminServiceImpl implements IAdminService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ToyItemMapper toyItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ToyCommentMapper toyCommentMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private LogUserBehaviorMapper logUserBehaviorMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("itemCount", toyItemMapper.selectCount(null));
        stats.put("orderCount", orderMapper.selectCount(null));
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("commentCount", toyCommentMapper.selectCount(null));

        // 1. 统计各 IP 系列的商品分布
        List<ToyItem> allItems = toyItemMapper.selectList(null);
        Map<String, Long> ipCountMap = allItems.stream()
                .filter(item -> item.getIpSeries() != null && !item.getIpSeries().isEmpty())
                .collect(Collectors.groupingBy(ToyItem::getIpSeries, Collectors.counting()));

        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map.Entry<String, Long> entry : ipCountMap.entrySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", entry.getKey());
            map.put("value", entry.getValue());
            pieData.add(map);
        }
        stats.put("pieData", pieData);

        // 2. 近七日交易订单趋势分析
        List<Order> allOrders = orderMapper.selectList(null);
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        Map<String, Long> dateCountMap = allOrders.stream()
                .filter(o -> o.getCreateTime() != null)
                .collect(Collectors.groupingBy(o -> sdf.format(o.getCreateTime()), Collectors.counting()));

        List<String> lineCategory = new ArrayList<>();
        List<Long> lineData = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -6);
        for (int i = 0; i < 7; i++) {
            String dateStr = sdf.format(cal.getTime());
            lineCategory.add(dateStr);
            lineData.add(dateCountMap.getOrDefault(dateStr, 0L));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        stats.put("lineCategory", lineCategory);
        stats.put("lineData", lineData);

        return stats;
    }

    @Override
    public Map<String, Object> getUserPersona(Long userId) {
        Map<String, Object> result = new HashMap<>();

        // 🌟 升级：Lambda 构建器确保强类型与无魔法字符串
        List<Order> orders = orderMapper.selectList(Wrappers.<Order>lambdaQuery().eq(Order::getUserId, userId));
        List<LogUserBehavior> behaviors = logUserBehaviorMapper.selectList(Wrappers.<LogUserBehavior>lambdaQuery().eq(LogUserBehavior::getUserId, userId));

        int frequency = orders.size();
        double monetary = orders.stream()
                .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount().doubleValue() : 0.0)
                .sum();

        // 活跃度计算逻辑 (Recency)
        Date lastActiveDate = null;
        Optional<Date> maxOrderDate = orders.stream().map(Order::getCreateTime).filter(Objects::nonNull).max(Date::compareTo);
        if (maxOrderDate.isPresent()) lastActiveDate = maxOrderDate.get();

        Optional<Date> maxBehaviorDate = behaviors.stream().map(LogUserBehavior::getCreateTime).filter(Objects::nonNull).max(Date::compareTo);
        if (maxBehaviorDate.isPresent()) {
            if (lastActiveDate == null || maxBehaviorDate.get().after(lastActiveDate)) {
                lastActiveDate = maxBehaviorDate.get();
            }
        }

        long recencyDays = -1;
        if (lastActiveDate != null) {
            recencyDays = (new Date().getTime() - lastActiveDate.getTime()) / (1000 * 3600 * 24);
        }

        result.put("R", recencyDays == -1 ? "尚未活动" : (recencyDays == 0 ? "今天" : recencyDays + " 天前"));
        result.put("F", frequency + " 次");
        result.put("M", "￥" + String.format("%.2f", monetary));

        // 价值阶层模型计算 (RFM 标签落地)
        String valueLevel = "流失/沉睡群体";
        if (frequency >= 5 && monetary >= 1000) valueLevel = "核心氪金玩家";
        else if (frequency >= 3) valueLevel = "高频忠实粉";
        else if (frequency > 0 && recencyDays <= 7) valueLevel = "活跃新星";
        else if (frequency > 0) valueLevel = "普通潜水买家";
        else if (!behaviors.isEmpty() && recencyDays <= 3) valueLevel = "高潜力未转化客群";
        result.put("valueLevel", valueLevel);

        List<String> tags = new ArrayList<>();
        Map<String, Long> ipCount = new HashMap<>();

        // 🌟 性能大重构：收集所有订单，采用批量 In 语句替代循环 selectById，彻底消除 N+1 查询隐患
        if (!orders.isEmpty()) {
            List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
            List<OrderItem> orderItems = orderItemMapper.selectList(Wrappers.<OrderItem>lambdaQuery().in(OrderItem::getOrderId, orderIds));

            if (!orderItems.isEmpty()) {
                List<Long> itemIds = orderItems.stream().map(OrderItem::getItemId).distinct().collect(Collectors.toList());
                List<ToyItem> toys = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery().in(ToyItem::getId, itemIds));
                Map<Long, ToyItem> toyMap = toys.stream().collect(Collectors.toMap(ToyItem::getId, t -> t));

                for (OrderItem item : orderItems) {
                    ToyItem toy = toyMap.get(item.getItemId());
                    if (toy != null && toy.getIpSeries() != null) {
                        ipCount.put(toy.getIpSeries(), ipCount.getOrDefault(toy.getIpSeries(), 0L) + 3L);
                    }
                }
            }
        }

        // 🌟 行为偏好批处理查询
        if (!behaviors.isEmpty()) {
            List<Long> behaviorItemIds = behaviors.stream().map(LogUserBehavior::getItemId).distinct().collect(Collectors.toList());
            List<ToyItem> behaviorToys = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery().in(ToyItem::getId, behaviorItemIds));
            Map<Long, ToyItem> behaviorToyMap = behaviorToys.stream().collect(Collectors.toMap(ToyItem::getId, t -> t));

            for (LogUserBehavior b : behaviors) {
                ToyItem toy = behaviorToyMap.get(b.getItemId());
                if (toy != null && toy.getIpSeries() != null) {
                    long weight = (b.getBehaviorType() != null && b.getBehaviorType() == 2) ? 2L : 1L;
                    ipCount.put(toy.getIpSeries(), ipCount.getOrDefault(toy.getIpSeries(), 0L) + weight);
                }
            }
        }

        // 3. 用户主客观标签推导
        if (monetary > 2000) tags.add("钞能力巨佬");
        if (frequency == 1) tags.add("初级尝鲜者");
        if (recencyDays != -1 && recencyDays <= 3) tags.add("近期极度活跃");
        if (frequency == 0 && behaviors.size() > 10) tags.add("重度白嫖党(爱逛不买)");

        ipCount.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(3)
                .forEach(e -> tags.add(e.getKey() + " 狂热粉"));

        if (tags.isEmpty()) tags.add("毫无偏好特征");
        result.put("tags", tags);

        // 4. 用户画像多维分析雷达图分数换算
        int rScore = recencyDays == -1 ? 0 : Math.max(0, 100 - (int) (recencyDays * 2));
        int fScore = Math.min(100, (frequency * 15) + (behaviors.size() * 2));
        int mScore = Math.min(100, (int) (monetary / 20));
        result.put("radarData", Arrays.asList(rScore, fScore, mScore));

        return result;
    }
}