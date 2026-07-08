package com.example.trendytoybackend.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data // Lombok 注解，自动生成 get/set 方法
public class RecommendVO {
    private Long itemId;            // 商品ID
    private String name;            // 商品名称
    private String ipSeries;        // IP系列
    private BigDecimal currentPrice;// 当前二手价
    private BigDecimal matchScore;  // 算法匹配度 (核心亮点)
    private String reason;          // 推荐理由
}