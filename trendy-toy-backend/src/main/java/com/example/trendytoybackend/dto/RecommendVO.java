package com.example.trendytoybackend.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 协同过滤算法推荐视图对象
 * 用于向前端传递经过模型计算后的商品及匹配度信息
 */
@Data
public class RecommendVO {
    private Long itemId;            // 商品ID
    private String name;            // 商品名称
    private String ipSeries;        // 归属IP系列
    private BigDecimal currentPrice;// 二手流转价格
    private BigDecimal matchScore;  // 算法多维特征匹配度得分
    private String reason;          // 推荐依据标签
}