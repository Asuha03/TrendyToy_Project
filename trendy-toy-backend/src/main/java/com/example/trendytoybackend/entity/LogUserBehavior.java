package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("log_user_behavior")
public class LogUserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long itemId;
    // 🌟 修复点 1：String 改成 Integer
    private Integer behaviorType;
    private Integer duration; // 顺便把你 SQL 里的停留时长加上
    private Date createTime;
}