package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}