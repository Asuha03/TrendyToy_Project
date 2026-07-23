package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import com.example.trendytoybackend.service.IToyItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 潮玩商品检索与多级分发业务实现类 (集成高可靠 Redis 分布式高速缓存机制)
 */
@Service
public class ToyItemServiceImpl extends ServiceImpl<ToyItemMapper, ToyItem> implements IToyItemService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Object getToyPage(Long page, Long size, String keyword, String ipSeries, String sortBy) throws Exception {
        String cacheKey = String.format("trendytoy:item:list:p%d:s%d:kw:%s:ip:%s:sort:%s",
                page, size,
                keyword != null ? keyword : "none",
                ipSeries != null ? ipSeries : "none",
                sortBy);

        // 🌟 优化：防 Redis 连接崩溃保护
        String cachedData = null;
        try {
            cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            System.err.println("WARN: Redis 缓存不可用，已自动降级回源 MySQL：" + e.getMessage());
        }

        if (cachedData != null) {
            return objectMapper.readValue(cachedData, Object.class);
        }

        Page<ToyItem> pageParam = new Page<>(page, size);
        var lambdaQuery = Wrappers.<ToyItem>lambdaQuery().eq(ToyItem::getStatus, 1);

        if (keyword != null && !keyword.trim().isEmpty()) {
            lambdaQuery.like(ToyItem::getName, keyword);
        }
        if (ipSeries != null && !ipSeries.trim().isEmpty()) {
            lambdaQuery.eq(ToyItem::getIpSeries, ipSeries);
        }

        if ("priceAsc".equals(sortBy)) {
            lambdaQuery.orderByAsc(ToyItem::getCurrentPrice);
        } else if ("priceDesc".equals(sortBy)) {
            lambdaQuery.orderByDesc(ToyItem::getCurrentPrice);
        } else if ("random".equals(sortBy)) {
            lambdaQuery.last("ORDER BY RAND()");
            return this.page(pageParam, lambdaQuery);
        } else {
            lambdaQuery.orderByDesc(ToyItem::getCreateTime);
        }

        IPage<ToyItem> result = this.page(pageParam, lambdaQuery);

        // 🌟 优化：写入缓存时同样加入异常保护
        try {
            String jsonResult = objectMapper.writeValueAsString(result);
            stringRedisTemplate.opsForValue().set(cacheKey, jsonResult, 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            // 仅记录警告，不阻断主流程
        }

        return result;
    }

    @Override
    public List<ToyItem> getSimilarRecommend(Long itemId) {
        try {
            // 首先尝试获取协同过滤相似矩阵计算出的相似玩具
            List<ToyItem> list = this.baseMapper.getSimilarToys(itemId);

            // 规则退避：若未计算相似矩阵，拉取同 IP 系列下的其它热门商品兜底展示
            if (list == null || list.isEmpty()) {
                ToyItem currentItem = this.getById(itemId);
                if (currentItem != null && currentItem.getIpSeries() != null) {
                    list = this.list(Wrappers.<ToyItem>lambdaQuery()
                            .eq(ToyItem::getIpSeries, currentItem.getIpSeries())
                            .ne(ToyItem::getId, itemId)
                            .eq(ToyItem::getStatus, 1)
                            .last("LIMIT 6"));
                }
            }
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getCategories() {
        return this.baseMapper.getCategoryStats();
    }
}