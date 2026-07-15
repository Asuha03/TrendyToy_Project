package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.entity.UserFavorite;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import com.example.trendytoybackend.mapper.UserFavoriteMapper;
import com.example.trendytoybackend.service.IUserFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 收藏夹核心业务实现类
 */
@Service
public class UserFavoriteServiceImpl extends ServiceImpl<UserFavoriteMapper, UserFavorite> implements IUserFavoriteService {

    @Autowired
    private ToyItemMapper toyItemMapper;

    @Override
    public boolean checkFavorite(Long userId, Long itemId) {
        return this.count(Wrappers.<UserFavorite>lambdaQuery()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getItemId, itemId)) > 0;
    }

    @Override
    public String toggleFavorite(Long userId, Long itemId) {
        var query = Wrappers.<UserFavorite>lambdaQuery()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getItemId, itemId);

        if (this.count(query) > 0) {
            this.remove(query);
            return "已取消收藏";
        } else {
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setItemId(itemId);
            favorite.setCreateTime(new Date());
            this.save(favorite);
            return "已添加至收藏夹";
        }
    }

    @Override
    public List<Map<String, Object>> getFavoriteList(Long userId) {
        // 1. 一键拉取当前用户名下的所有收藏夹明细
        List<UserFavorite> favs = this.list(Wrappers.<UserFavorite>lambdaQuery()
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreateTime));

        List<Map<String, Object>> resultList = new ArrayList<>();
        if (favs == null || favs.isEmpty()) {
            return resultList;
        }

        // 🌟 性能大重构：收集收藏夹中的商品主键 ID，采用单次 In 语句批量拉取，彻底消灭循环内单点查询的 N+1 性能死结
        List<Long> itemIds = favs.stream().map(UserFavorite::getItemId).distinct().collect(Collectors.toList());
        List<ToyItem> toys = toyItemMapper.selectList(Wrappers.<ToyItem>lambdaQuery().in(ToyItem::getId, itemIds));
        Map<Long, ToyItem> toyMap = toys.stream().collect(Collectors.toMap(ToyItem::getId, t -> t));

        for (UserFavorite fav : favs) {
            ToyItem toy = toyMap.get(fav.getItemId());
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