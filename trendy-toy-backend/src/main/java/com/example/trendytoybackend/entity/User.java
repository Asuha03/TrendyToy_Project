package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 平台用户实体类
 */
@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;        // 登录账号
    private String password;        // MD5加密密码
    private String role;            // 角色权限 (USER:普通买家, ADMIN:系统管理员)
    private Integer budgetLevel;    // 预算等级偏好 (1:低消费, 2:中消费, 3:重度玩家)
    private Date createTime;        // 注册时间
}