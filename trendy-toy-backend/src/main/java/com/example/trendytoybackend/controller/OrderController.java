package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.Cart;
import com.example.trendytoybackend.entity.Order;
import com.example.trendytoybackend.entity.OrderItem;
import com.example.trendytoybackend.mapper.CartMapper;
import com.example.trendytoybackend.mapper.OrderItemMapper;
import com.example.trendytoybackend.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@CrossOrigin
public class OrderController {

    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;

    @PostMapping("/checkout/{userId}")
    @Transactional(rollbackFor = Exception.class)
    public Object checkout(@PathVariable Long userId) {

        List<Map<String, Object>> cartList = cartMapper.getCartListWithItemDetails(userId);
        if (cartList == null || cartList.isEmpty()) {
            return "结算失败：您的购物车空空如也！";
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : cartList) {
            BigDecimal price = new BigDecimal(item.get("price").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(quantity)));
        }

        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis() + (int)(Math.random() * 900 + 100));
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(1);
        order.setCreateTime(new Date());
        order.setPayTime(new Date());
        orderMapper.insert(order);

        for (Map<String, Object> item : cartList) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setItemId(Long.valueOf(item.get("itemId").toString()));
            orderItem.setItemName(item.get("name").toString());
            orderItem.setItemPrice(new BigDecimal(item.get("price").toString()));
            orderItem.setQuantity(Integer.parseInt(item.get("quantity").toString()));
            orderItem.setItemImage(item.get("imageUrl") != null ? item.get("imageUrl").toString() : "");
            orderItemMapper.insert(orderItem);
        }

        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        cartMapper.delete(queryWrapper);

        return order;
    }

    // 🌟 修复点：深度关联查询！不仅查出订单，还查出订单里的商品清单！
    @GetMapping("/list/{userId}")
    public List<Map<String, Object>> getUserOrders(@PathVariable Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        List<Order> orders = orderMapper.selectList(queryWrapper);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Order order : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("createTime", order.getCreateTime());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());

            // 拿着查出来的订单ID，去订单明细表(OrderItem)里查出这单到底买了啥
            QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
            itemQuery.eq("order_id", order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemQuery);

            map.put("items", items); // 把商品明细塞进结果里发给前端
            result.add(map);
        }
        return result;
    }
}