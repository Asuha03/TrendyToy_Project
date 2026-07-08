package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("biz_order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;     // 关联的订单主表ID
    private Long itemId;      // 买的商品ID
    private String itemName;  // 购买时的商品名称快照
    private BigDecimal itemPrice; // 购买时的单价快照
    private Integer quantity; // 数量
    private String itemImage; // 商品小图
}