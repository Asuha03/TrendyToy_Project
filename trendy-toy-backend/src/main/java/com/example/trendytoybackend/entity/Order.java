package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 交易订单主表实体类
 */
@Data
@TableName("biz_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;         // 唯一订单流水号
    private Long userId;            // 归属买家ID
    private BigDecimal totalAmount; // 订单总金额
    private Integer status;         // 订单生命周期状态 (0:待支付, 1:待发货, 2:已发货, 3:已完成)
    private Date createTime;        // 创单时间
    private Date payTime;           // 支付时间
}