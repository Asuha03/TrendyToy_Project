package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 潮玩商品实体类
 */
@Data
@TableName("biz_toy_item")
public class ToyItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;            // 潮玩名称
    private String ipSeries;        // 归属IP系列
    private BigDecimal issuePrice;  // 官方发行价
    private BigDecimal currentPrice;// 二手流转价
    private Integer status;         // 商品状态 (0:下架, 1:上架)
    private Date createTime;        // 入库时间
    private String imageUrl;        // 商品首图链接
    private String description;     // 商品详尽描述
}