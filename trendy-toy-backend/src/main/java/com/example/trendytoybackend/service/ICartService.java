package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.Cart;
import java.util.List;
import java.util.Map;

/**
 * 购物车核心业务接口
 */
public interface ICartService extends IService<Cart> {

    /**
     * 商品加入购物车
     */
    String addToCart(Cart cart);

    /**
     * 查询用户购物车内商品的详细信息快照列表
     */
    List<Map<String, Object>> getCartList(Long userId);

    /**
     * 移除购物车中的指定项
     */
    String removeFromCart(Long cartId);
}