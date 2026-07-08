package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.ToyComment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ToyCommentMapper extends BaseMapper<ToyComment> {
}