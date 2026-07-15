package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 交易订单子表实体类 (商品交易快照)
 */
@Data
@TableName("biz_order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;         // 级联订单主表ID
    private Long itemId;          // 级联商品ID
    private String itemName;      // 商品名称快照 (防止后期商品改名影响历史订单)
    private BigDecimal itemPrice; // 交易单价快照
    private Integer quantity;     // 购买明细数量
    private String itemImage;     // 交易首图快照
}