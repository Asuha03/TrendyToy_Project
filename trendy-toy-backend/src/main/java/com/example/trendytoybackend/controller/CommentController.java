package com.example.trendytoybackend.controller;

import com.example.trendytoybackend.entity.ToyComment;
import com.example.trendytoybackend.service.IToyCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 潮玩商品评价控制器
 */
@RestController
@RequestMapping("/api/comment")
@CrossOrigin
public class CommentController {

    @Autowired
    private IToyCommentService commentService;

    @PostMapping("/add")
    public String addComment(@RequestBody ToyComment comment) {
        return commentService.addComment(comment);
    }
}