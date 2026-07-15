package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.ToyItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

/**
 * 潮玩商品数据持久层接口
 */
@Mapper
public interface ToyItemMapper extends BaseMapper<ToyItem> {

    @Select("SELECT t.* FROM biz_toy_item t " +
            "JOIN algo_item_similarity a ON t.id = a.similar_item_id " +
            "WHERE a.item_id = #{itemId} " +
            "ORDER BY a.score DESC LIMIT 6")
    List<ToyItem> getSimilarToys(@Param("itemId") Long itemId);

    @Select("SELECT ip_series as name, COUNT(*) as count FROM biz_toy_item GROUP BY ip_series ORDER BY count DESC")
    List<Map<String, Object>> getCategoryStats();
}