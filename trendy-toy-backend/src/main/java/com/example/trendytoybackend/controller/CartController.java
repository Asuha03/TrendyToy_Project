package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.Cart;
import com.example.trendytoybackend.service.ICartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车业务控制器
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin
public class CartController {

    @Autowired
    private ICartService cartService;

    @PostMapping("/add")
    public String addToCart(@RequestBody Cart cart) {
        return cartService.addToCart(cart);
    }

    @GetMapping("/list/{userId}")
    public List<Map<String, Object>> getCartList(@PathVariable Long userId) {
        return cartService.getCartList(userId);
    }

    @DeleteMapping("/remove/{cartId}")
    public String removeFromCart(@PathVariable Long cartId) {
        return cartService.removeFromCart(cartId);
    }
}