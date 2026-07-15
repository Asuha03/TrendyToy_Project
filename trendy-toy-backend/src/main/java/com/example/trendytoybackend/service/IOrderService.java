package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.Order;
import java.util.List;
import java.util.Map;

/**
 * 订单生命周期与支付业务接口
 */
public interface IOrderService extends IService<Order> {

    /**
     * 结算购物车并生成核心订单与明细快照
     */
    Object checkout(Long userId);

    /**
     * 获取指定买家的交易订单列表明细
     */
    List<Map<String, Object>> getUserOrders(Long userId);

    /**
     * 后台获取系统全量用户的交易订单明细列表
     */
    List<Map<String, Object>> getAllOrdersForAdmin();

    /**
     * 后台订单一键发货
     */
    String shipOrder(Long orderId);

    /**
     * 买家确认收货完成交易
     */
    String receiveOrder(Long orderId);
}