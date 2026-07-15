package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 用户全域行为日志实体类
 * 用于沉淀实时埋点数据，支撑推荐算法与画像模型训练
 */
@Data
@TableName("log_user_behavior")
public class LogUserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;        // 行为触发用户ID
    private Long itemId;        // 作用商品ID
    private Integer behaviorType; // 行为枚举类型 (1:浏览, 2:收藏, 3:加购, 4:购买)
    private Integer duration;   // 页面停留时长(秒)
    private Date createTime;    // 埋点时间戳
}