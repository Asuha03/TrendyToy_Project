package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 购物车实体类
 */
@Data
@TableName("biz_cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;     // 关联用户ID
    private Long itemId;     // 关联商品ID
    private Integer quantity;// 加购数量
    private Date createTime; // 首次加购时间
}