package com.example.trendytoybackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.trendytoybackend.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

/**
 * 购物车数据持久层接口
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    @Select("SELECT c.id as cartId, c.item_id as itemId, c.quantity, " +
            "t.name, t.current_price as price, t.image_url as imageUrl, t.ip_series as ipSeries " +
            "FROM biz_cart c JOIN biz_toy_item t ON c.item_id = t.id " +
            "WHERE c.user_id = #{userId} " +
            "ORDER BY c.create_time DESC")
    List<Map<String, Object>> getCartListWithItemDetails(@Param("userId") Long userId);
}