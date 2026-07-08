package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("biz_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;       // 订单流水号
    private Long userId;          // 购买人
    private BigDecimal totalAmount; // 订单总计金额
    private Integer status;       // 状态: 0待付款, 1已付款...
    private Date createTime;
    private Date payTime;         // 支付时间
}