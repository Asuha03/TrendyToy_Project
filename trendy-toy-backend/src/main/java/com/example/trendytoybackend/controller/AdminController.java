package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.Order;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.mapper.OrderMapper;
import com.example.trendytoybackend.mapper.ToyCommentMapper;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import com.example.trendytoybackend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ToyItemMapper toyItemMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ToyCommentMapper toyCommentMapper;

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 🌟 100% 真实读取数据库的数据！绝无假货！
        stats.put("itemCount", toyItemMapper.selectCount(null));
        stats.put("orderCount", orderMapper.selectCount(null));
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("commentCount", toyCommentMapper.selectCount(null));

        // 🌟 饼图：各大 IP 潮玩库存真实占比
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

        // 🌟 折线图：近 7 日真实订单成交趋势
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
}