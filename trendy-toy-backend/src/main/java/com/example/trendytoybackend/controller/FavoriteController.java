package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.service.IUserFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 潮玩收藏业务控制器
 */
@RestController
@RequestMapping("/api/favorite")
@CrossOrigin
public class FavoriteController {

    @Autowired
    private IUserFavoriteService favoriteService;

    @GetMapping("/check")
    public boolean checkFavorite(@RequestParam Long userId, @RequestParam Long itemId) {
        return favoriteService.checkFavorite(userId, itemId);
    }

    @PostMapping("/toggle")
    public String toggleFavorite(@RequestParam Long userId, @RequestParam Long itemId) {
        return favoriteService.toggleFavorite(userId, itemId);
    }

    @GetMapping("/list")
    public List<Map<String, Object>> getFavoriteList(@RequestParam Long userId) {
        return favoriteService.getFavoriteList(userId);
    }
}