package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.service.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单交易与结算控制器
 */
@RestController
@RequestMapping("/api/order")
@CrossOrigin
public class OrderController {

    @Autowired
    private IOrderService orderService;

    @PostMapping("/checkout/{userId}")
    public Object checkout(@PathVariable Long userId) {
        return orderService.checkout(userId);
    }

    @GetMapping("/list/{userId}")
    public List<Map<String, Object>> getUserOrders(@PathVariable Long userId) {
        return orderService.getUserOrders(userId);
    }

    @GetMapping("/admin/list")
    public List<Map<String, Object>> getAllOrdersForAdmin() {
        return orderService.getAllOrdersForAdmin();
    }

    @PostMapping("/admin/ship/{orderId}")
    public String shipOrder(@PathVariable Long orderId) {
        return orderService.shipOrder(orderId);
    }

    @PostMapping("/receive/{orderId}")
    public String receiveOrder(@PathVariable Long orderId) {
        return orderService.receiveOrder(orderId);
    }
}