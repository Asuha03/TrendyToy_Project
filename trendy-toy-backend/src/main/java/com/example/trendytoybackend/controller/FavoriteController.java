package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.entity.UserFavorite;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import com.example.trendytoybackend.mapper.UserFavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/favorite")
@CrossOrigin
public class FavoriteController {

    @Autowired
    private UserFavoriteMapper favoriteMapper;

    @Autowired
    private ToyItemMapper toyItemMapper;

    // 1. 查询是否已收藏 (保持原样)
    @GetMapping("/check")
    public boolean checkFavorite(@RequestParam Long userId, @RequestParam Long itemId) {
        QueryWrapper<UserFavorite> query = new QueryWrapper<>();
        query.eq("user_id", userId).eq("item_id", itemId);
        return favoriteMapper.selectCount(query) > 0;
    }

    // 2. 切换收藏状态 (保持原样)
    @PostMapping("/toggle")
    public String toggleFavorite(@RequestParam Long userId, @RequestParam Long itemId) {
        QueryWrapper<UserFavorite> query = new QueryWrapper<>();
        query.eq("user_id", userId).eq("item_id", itemId);

        if (favoriteMapper.selectCount(query) > 0) {
            favoriteMapper.delete(query);
            return "取消收藏成功";
        } else {
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setItemId(itemId);
            favorite.setCreateTime(new Date());
            favoriteMapper.insert(favorite);
            return "收藏成功";
        }
    }

    // 🌟 3. 新增：获取买家的完整收藏列表 (带商品图文信息)
    @GetMapping("/list")
    public List<Map<String, Object>> getFavoriteList(@RequestParam Long userId) {
        QueryWrapper<UserFavorite> query = new QueryWrapper<>();
        query.eq("user_id", userId).orderByDesc("create_time");
        List<UserFavorite> favs = favoriteMapper.selectList(query);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (UserFavorite fav : favs) {
            // 拿着收藏表里的 itemId，去商品表里查详情
            ToyItem toy = toyItemMapper.selectById(fav.getItemId());
            if (toy != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", fav.getId());
                map.put("itemId", toy.getId());
                map.put("itemName", toy.getName());
                map.put("imageUrl", toy.getImageUrl());
                map.put("price", toy.getCurrentPrice());
                resultList.add(map);
            }
        }
        return resultList;
    }
}