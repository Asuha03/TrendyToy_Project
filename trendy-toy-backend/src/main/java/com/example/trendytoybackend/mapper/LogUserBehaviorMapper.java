package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.LogUserBehavior;
import org.apache.ibatis.annotations.Mapper;

/**
 * 全域行为日志数据持久层接口
 */
@Mapper
public interface LogUserBehaviorMapper extends BaseMapper<LogUserBehavior> {
}