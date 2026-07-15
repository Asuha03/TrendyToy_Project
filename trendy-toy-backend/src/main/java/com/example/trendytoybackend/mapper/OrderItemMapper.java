package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单交易快照数据持久层接口
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}