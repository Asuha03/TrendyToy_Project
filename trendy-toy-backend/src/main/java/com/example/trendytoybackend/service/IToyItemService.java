package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.ToyItem;
import java.util.List;
import java.util.Map;

/**
 * 潮玩商品核心业务接口
 */
public interface IToyItemService extends IService<ToyItem> {

    /**
     * 带缓存保障的商品全能检索与分页列表
     */
    Object getToyPage(Long page, Long size, String keyword, String ipSeries, String sortBy) throws Exception;

    /**
     * 查询关联商品的相似潮玩列表 (协同算法召回)
     */
    List<ToyItem> getSimilarRecommend(Long itemId);

    /**
     * 统计获取当前全量 IP 分类及其关联的商品数量
     */
    List<Map<String, Object>> getCategories();
}