package com.example.trendytoybackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("biz_toy_item")
public class ToyItem {
    // 告诉 MyBatis-Plus 主键是自增的
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String ipSeries;
    private BigDecimal issuePrice;
    private java.math.BigDecimal currentPrice;
    private Integer status;
    private java.util.Date createTime;

    // 🌟 加上这行：映射数据库里的 image_url 字段
    private String imageUrl;

    // 如果你没有用 @Data 注解，记得顺手生成一下 imageUrl 的 getter 和 setter 哦！
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    // 🌟 新增：商品详细长文本简介
    private String description;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

