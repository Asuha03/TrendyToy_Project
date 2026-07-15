package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 潮玩商品买家评价实体类
 */
@Data // 🌟 升级：引入 Lombok，直接干掉那几十行沉余的 getter/setter
@TableName("biz_toy_comment")
public class ToyComment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long itemId;        // 评价的商品ID
    private Long userId;        // 评价的用户ID
    private Integer rating;     // 评价星级评分 (1-5星)
    private String reviewText;  // 用户主观评价内容
    private Date commentTime;   // 评价落库时间
}