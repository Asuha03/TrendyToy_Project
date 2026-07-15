package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.trendytoybackend.entity.ToyComment;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.service.IToyCommentService;
import com.example.trendytoybackend.service.IToyItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 潮玩商品核心业务控制器
 */
@RestController
@RequestMapping("/api/toy")
@CrossOrigin
public class ToyItemController {

    @Autowired
    private IToyItemService toyItemService;

    @Autowired
    private IToyCommentService toyCommentService;

    @GetMapping("/list")
    public Object getToyPage(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "24") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ipSeries,
            @RequestParam(required = false, defaultValue = "default") String sortBy) throws Exception {
        return toyItemService.getToyPage(page, size, keyword, ipSeries, sortBy);
    }

    @GetMapping("/detail")
    public ToyItem getToyDetail(@RequestParam Long id) {
        ToyItem item = toyItemService.getById(id);
        if (item == null) {
            throw new RuntimeException("哎呀，该商品可能已被外星人买走啦！");
        }
        return item;
    }

    @PostMapping("/add")
    public String addToy(@RequestBody ToyItem toyItem) {
        toyItem.setCreateTime(new Date());
        toyItem.setStatus(1);
        toyItemService.save(toyItem);
        return "新增成功";
    }

    @PutMapping("/update")
    public String updateToy(@RequestBody ToyItem toyItem) {
        toyItemService.updateById(toyItem);
        return "修改成功";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteToy(@PathVariable Long id) {
        toyItemService.removeById(id);
        return "删除成功";
    }

    @GetMapping("/recommend/similar")
    public List<ToyItem> getSimilarRecommend(@RequestParam Long itemId) {
        return toyItemService.getSimilarRecommend(itemId);
    }

    @GetMapping("/comments")
    public List<ToyComment> getItemComments(@RequestParam Long itemId) {
        // 🌟 升级：采用 LambdaQueryWrapper 消除硬编码，实现安全的强类型查询
        return toyCommentService.list(
                Wrappers.<ToyComment>lambdaQuery()
                        .eq(ToyComment::getItemId, itemId)
                        .orderByDesc(ToyComment::getCommentTime)
                        .last("LIMIT 20")
        );
    }

    @GetMapping("/categories")
    public List<Map<String, Object>> getCategories() {
        return toyItemService.getCategories();
    }
}