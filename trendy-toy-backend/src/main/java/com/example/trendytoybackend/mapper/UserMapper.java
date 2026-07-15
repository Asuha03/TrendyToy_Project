package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据持久层接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}