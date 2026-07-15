package com.example.trendytoybackend.mapper;

import com.example.trendytoybackend.dto.RecommendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 协同过滤推荐数据模型访问层接口
 */
@Mapper
public interface RecommendMapper {

    @Select("SELECT r.recommend_item_id AS itemId, t.name, t.ip_series AS ipSeries, " +
            "t.current_price AS currentPrice, r.match_score AS matchScore, r.reason " +
            "FROM data_recommend_list r " +
            "JOIN biz_toy_item t ON r.recommend_item_id = t.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.match_score DESC")
    List<RecommendVO> getRecommendListByUserId(@Param("userId") Long userId);
}