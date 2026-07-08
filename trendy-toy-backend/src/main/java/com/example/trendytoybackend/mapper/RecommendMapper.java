package com.example.trendytoybackend.mapper;

import com.example.trendytoybackend.entity.RecommendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface RecommendMapper {

    // 联表查询：将推荐表和潮玩商品表连接，根据匹配度降序排列
    @Select("SELECT r.recommend_item_id AS itemId, t.name, t.ip_series AS ipSeries, " +
            "t.current_price AS currentPrice, r.match_score AS matchScore, r.reason " +
            "FROM data_recommend_list r " +
            "JOIN biz_toy_item t ON r.recommend_item_id = t.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.match_score DESC")
    List<RecommendVO> getRecommendListByUserId(@Param("userId") Long userId);
}