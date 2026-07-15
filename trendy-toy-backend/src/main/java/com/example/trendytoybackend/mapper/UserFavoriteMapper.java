package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品收藏关联数据持久层接口
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
}