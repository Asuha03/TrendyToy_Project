package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.Cart;
import com.example.trendytoybackend.mapper.CartMapper;
import com.example.trendytoybackend.service.ICartService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 购物车核心业务实现类
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

    @Override
    public String addToCart(Cart cart) {
        // 🌟 升级：采用强类型查询替代硬编码字符串条件查询
        Cart existCart = this.getOne(Wrappers.<Cart>lambdaQuery()
                .eq(Cart::getUserId, cart.getUserId())
                .eq(Cart::getItemId, cart.getItemId())
                .last("LIMIT 1"));

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + 1);
            this.updateById(existCart);
        } else {
            cart.setCreateTime(new Date());
            if (cart.getQuantity() == null) {
                cart.setQuantity(1);
            }
            this.save(cart);
        }
        return "成功加入购物车";
    }

    @Override
    public List<Map<String, Object>> getCartList(Long userId) {
        return this.baseMapper.getCartListWithItemDetails(userId);
    }

    @Override
    public String removeFromCart(Long cartId) {
        this.removeById(cartId);
        return "已从购物车移除";
    }
}