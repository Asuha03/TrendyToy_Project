package com.example.trendytoybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.trendytoybackend.entity.ToyComment;

/**
 * 商品买家评论与互动业务接口
 */
public interface IToyCommentService extends IService<ToyComment> {

    /**
     * 添加评价
     */
    String addComment(ToyComment comment);
}