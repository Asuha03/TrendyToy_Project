package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.ToyComment;
import com.example.trendytoybackend.mapper.ToyCommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/api/comment")
@CrossOrigin
public class CommentController {

    @Autowired
    private ToyCommentMapper commentMapper;

    // 🌟 接收买家的星级打分和文字评价
    @PostMapping("/add")
    public String addComment(@RequestBody ToyComment comment) {
        // 设置评价时间为当前时间
        comment.setCommentTime(new Date());
        commentMapper.insert(comment);
        return "✅ 评价已成功落库！";
    }
}