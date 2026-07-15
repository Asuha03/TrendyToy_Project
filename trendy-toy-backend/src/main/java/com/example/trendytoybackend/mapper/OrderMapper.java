package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 交易订单数据持久层接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}