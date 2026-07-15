package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.ToyComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 潮玩商品评价数据持久层接口
 */
@Mapper
public interface ToyCommentMapper extends BaseMapper<ToyComment> {
}