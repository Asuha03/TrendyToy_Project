package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.Cart;
import com.example.trendytoybackend.entity.Order;
import com.example.trendytoybackend.entity.OrderItem;
import com.example.trendytoybackend.mapper.CartMapper;
import com.example.trendytoybackend.mapper.OrderItemMapper;
import com.example.trendytoybackend.mapper.OrderMapper;
import com.example.trendytoybackend.service.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单生命周期与交易计算业务实现类
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class) // 强事务控制，确保下单操作与购物车清除具备 ACID 属性
    public Object checkout(Long userId) {
        List<Map<String, Object>> cartList = cartMapper.getCartListWithItemDetails(userId);
        if (cartList == null || cartList.isEmpty()) {
            return "结算失败：您的购物车空空如也";
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : cartList) {
            BigDecimal price = new BigDecimal(item.get("price").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(quantity)));
        }

        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis() + (int) (Math.random() * 900 + 100));
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(1); // 默认设置为 1: 已付款待发货
        order.setCreateTime(new Date());
        order.setPayTime(new Date());
        this.save(order);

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

        // 清空当前用户购物车
        cartMapper.delete(Wrappers.<Cart>lambdaQuery().eq(Cart::getUserId, userId));

        return order;
    }

    @Override
    public List<Map<String, Object>> getUserOrders(Long userId) {
        List<Order> orders = this.list(Wrappers.<Order>lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime));
        return buildOrderDetails(orders);
    }

    @Override
    public List<Map<String, Object>> getAllOrdersForAdmin() {
        List<Order> orders = this.list(Wrappers.<Order>lambdaQuery()
                .orderByDesc(Order::getCreateTime));
        return buildOrderDetails(orders);
    }

    private List<Map<String, Object>> buildOrderDetails(List<Order> orders) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (orders == null || orders.isEmpty()) {
            return result;
        }

        // 🌟 性能大重构：收集所有 orderId，一枪头 In 出来，绝对不在 for 循环里调用 mapper.selectList 触发 N+1 数据库雪崩
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> allItems = orderItemMapper.selectList(Wrappers.<OrderItem>lambdaQuery().in(OrderItem::getOrderId, orderIds));
        Map<Long, List<OrderItem>> itemMapByOrderId = allItems.stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

        for (Order order : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("createTime", order.getCreateTime());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("items", itemMapByOrderId.getOrDefault(order.getId(), Collections.emptyList()));
            result.add(map);
        }
        return result;
    }

    @Override
    public String shipOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order != null && order.getStatus() == 1) {
            order.setStatus(2);
            this.updateById(order);
            return "发货成功";
        }
        return "发货失败，订单不存在或不处于待发货状态";
    }

    @Override
    public String receiveOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order != null && order.getStatus() == 2) {
            order.setStatus(3);
            this.updateById(order);
            return "收货成功";
        }
        return "收货失败";
    }
}