package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.ToyItem;
import org.apache.ibatis.annotations.Mapper; // 🌟 必须导入这个包
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper // 🌟 核心修复点：贴上这个标签，告诉 Spring Boot 这是一个 Mapper！
public interface ToyItemMapper extends BaseMapper<ToyItem> {

    // 大数据推荐核心 SQL
    @Select("SELECT t.* FROM biz_toy_item t " +
            "JOIN algo_item_similarity a ON t.id = a.similar_item_id " +
            "WHERE a.item_id = #{itemId} " +
            "ORDER BY a.score DESC LIMIT 6")
    List<ToyItem> getSimilarToys(@Param("itemId") Long itemId);
    // 🌟 新增：动态获取所有分类及其对应的商品数量
    @Select("SELECT ip_series as name, COUNT(*) as count FROM biz_toy_item GROUP BY ip_series ORDER BY count DESC")
    List<java.util.Map<String, Object>> getCategoryStats();

}