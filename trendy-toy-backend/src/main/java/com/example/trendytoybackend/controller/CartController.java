package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.Cart;
import com.example.trendytoybackend.mapper.CartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin // 🌟 必须放行跨域
public class CartController {

    @Autowired
    private CartMapper cartMapper;

    // 1. 🛒 加入购物车 (带有智能合并逻辑)
    @PostMapping("/add")
    public String addToCart(@RequestBody Cart cart) {
        // 先查一下，这个用户的购物车里是不是已经有这件商品了？
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", cart.getUserId())
                .eq("item_id", cart.getItemId())
                .last("LIMIT 1");

        Cart existCart = cartMapper.selectOne(queryWrapper);

        if (existCart != null) {
            // 🌟 智能合并：如果已经有了，数量直接 +1，而不是新增一条记录
            existCart.setQuantity(existCart.getQuantity() + 1);
            cartMapper.updateById(existCart);
        } else {
            // 如果没有，作为新记录插入
            cart.setCreateTime(new Date());
            if (cart.getQuantity() == null) {
                cart.setQuantity(1);
            }
            cartMapper.insert(cart);
        }
        return "✅ 成功加入购物车！";
    }

    // 2. 📋 获取某人的购物车列表 (调用我们手写的联表 SQL)
    @GetMapping("/list/{userId}")
    public List<Map<String, Object>> getCartList(@PathVariable Long userId) {
        return cartMapper.getCartListWithItemDetails(userId);
    }

    // 3. 🗑️ 移出购物车
    @DeleteMapping("/remove/{cartId}")
    public String removeFromCart(@PathVariable Long cartId) {
        cartMapper.deleteById(cartId);
        return "✅ 已从购物车移除！";
    }
}