package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.UserFavorite;
import java.util.List;
import java.util.Map;

/**
 * 收藏夹核心业务接口
 */
public interface IUserFavoriteService extends IService<UserFavorite> {

    /**
     * 判断用户是否已收藏目标商品
     */
    boolean checkFavorite(Long userId, Long itemId);

    /**
     * 原子切换收藏状态 (加收藏 / 取消收藏)
     */
    String toggleFavorite(Long userId, Long itemId);

    /**
     * 提取用户的全量收藏商品明细列表
     */
    List<Map<String, Object>> getFavoriteList(Long userId);
}