package com.example.trendytoybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.trendytoybackend.entity.ToyComment;
import com.example.trendytoybackend.mapper.ToyCommentMapper;
import com.example.trendytoybackend.service.IToyCommentService;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 商品评价业务实现类
 */
@Service
public class ToyCommentServiceImpl extends ServiceImpl<ToyCommentMapper, ToyComment> implements IToyCommentService {

    @Override
    public String addComment(ToyComment comment) {
        comment.setCommentTime(new Date());
        this.save(comment);
        return "评价提交成功";
    }
}