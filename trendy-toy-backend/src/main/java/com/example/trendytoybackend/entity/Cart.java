package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data // 自动生成 Getter 和 Setter
@TableName("biz_cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;     // 谁买的
    private Long itemId;     // 买的啥
    private Integer quantity;// 买几个
    private Date createTime; // 加入时间
}