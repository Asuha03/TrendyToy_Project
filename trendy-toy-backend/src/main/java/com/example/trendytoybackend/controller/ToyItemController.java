package com.example.trendytoybackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.trendytoybackend.entity.ToyItem;
import com.example.trendytoybackend.mapper.ToyItemMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/toy")
@CrossOrigin

public class ToyItemController {

    @Autowired
    private ToyItemMapper toyItemMapper;
    @Autowired
    private com.example.trendytoybackend.mapper.ToyCommentMapper toyCommentMapper;

    // ==========================================
    // 传统 CRUD 接口：获取商品列表 (支持物理分页 + 动态排序)
    // ==========================================
    @GetMapping("/list")
    public com.baomidou.mybatisplus.core.metadata.IPage<ToyItem> getToyPage(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "24") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ipSeries,
            @RequestParam(required = false, defaultValue = "default") String sortBy) { // 🌟 新增 sortBy 参数

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ToyItem> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);

        QueryWrapper<ToyItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("name", keyword);
        }
        if (ipSeries != null && !ipSeries.trim().isEmpty()) {
            queryWrapper.eq("ip_series", ipSeries);
        }

        // 🌟 核心：根据前端传来的排序标识，动态组装 SQL
        if ("priceAsc".equals(sortBy)) {
            queryWrapper.orderByAsc("current_price");  // 价格从低到高
        } else if ("priceDesc".equals(sortBy)) {
            queryWrapper.orderByDesc("current_price"); // 价格从高到低
        } else if ("random".equals(sortBy)) {
            queryWrapper.last("ORDER BY RAND()");      // 🌟 随机换一批：每次查出来的都不一样！
        } else {
            queryWrapper.orderByDesc("create_time");   // 默认最新上架
        }

        return toyItemMapper.selectPage(pageParam, queryWrapper);
    }

    // ==========================================
    // 传统 CRUD 接口：获取单条商品详情
    // ==========================================
    @GetMapping("/detail")
    public ToyItem getToyDetail(@RequestParam Long id) {
        // 直接调用 MyBatis-Plus 内置的根据 ID 查询方法
        ToyItem item = toyItemMapper.selectById(id);
        if (item == null) {
            throw new RuntimeException("哎呀，该商品可能已被外星人买走啦！");
        }
        return item;
    }

    // ==========================================
    // 大数据工程特色接口：一键触发 Java 爬虫更新商品库
    // ==========================================
    // ==========================================
    // 大数据工程特色接口：多品类、多页码批量深度抓取真实电商数据
    // ==========================================
    @PostMapping("/spider/sync")
    public String syncToyDataFromWeb() {
        // 1. 定义大数据的抓取矩阵：横向覆盖 6 个潮玩主流大类
        String[] keywords = {"泡泡玛特", "高达模型", "漫威手办", "三丽鸥", "乐高玩具", "盲盒"};

        // 2. 纵向深度：每个品类连续抓取 3 页数据 (当当网每页约60条)
        int maxPagesPerKeyword = 3;

        int totalCrawlCount = 0;
        long startTime = System.currentTimeMillis();

        try {
            for (String keyword : keywords) {
                for (int page = 1; page <= maxPagesPerKeyword; page++) {
                    // 构造带页码和关键词的当当网真实真实搜索 URL
                    // URL 中的关键词需要转换成网络编码，防止乱码
                    String encodedKey = java.net.URLEncoder.encode(keyword, "GBK");
                    String targetUrl = "http://search.dangdang.com/?key=" + encodedKey + "&page_index=" + page;

                    // 发起请求，伪装浏览器，并设置 10 秒超时防止卡死
                    Document doc = Jsoup.connect(targetUrl)
                            .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                            .timeout(10000)
                            .get();

                    Elements toyElements = doc.select("ul.big_img li");
                    if (toyElements.isEmpty()) {
                        continue; // 如果该页没数据，跳过
                    }

                    for (Element element : toyElements) {
                        String toyName = element.select("p.name a").text();
                        String priceStr = element.select("p.price span.search_now_price").text().replace("¥", "");

                        if (!toyName.isEmpty() && !priceStr.isEmpty()) {
                            ToyItem item = new ToyItem();
                            item.setName(toyName);

                            // 🌟 动态大数据清洗逻辑：根据真实商品名包含的关键字，自动打上归属 IP
                            if (toyName.contains("高达") || toyName.contains("机甲")) {
                                item.setIpSeries("高达(Gundam)");
                            } else if (toyName.contains("漫威") || toyName.contains("复仇者") || toyName.contains("蜘蛛侠")) {
                                item.setIpSeries("漫威(Marvel)");
                            } else if (toyName.contains("三丽鸥") || toyName.contains("库洛米") || toyName.contains("大耳狗")) {
                                item.setIpSeries("三丽鸥");
                            } else if (toyName.contains("乐高") || toyName.contains("积木")) {
                                item.setIpSeries("乐高(Lego)");
                            } else {
                                // 默认归入泡泡玛特池
                                item.setIpSeries("泡泡玛特(Dimoo)");
                            }

                            // 价格处理
                            java.math.BigDecimal originalPrice = new java.math.BigDecimal(priceStr);
                            item.setIssuePrice(originalPrice);

                            // 模拟二手市场的溢价与折价生态
                            double factor = toyName.contains("隐藏") || toyName.contains("限定") ? 1.5 : (0.5 + Math.random() * 0.4);
                            item.setCurrentPrice(originalPrice.multiply(new java.math.BigDecimal(factor)).setScale(2, java.math.RoundingMode.HALF_UP));

                            item.setStatus(1);
                            item.setCreateTime(new java.util.Date());

                            // 写入 MySQL 商品表
                            toyItemMapper.insert(item);
                            totalCrawlCount++;
                        }
                    }

                    // 🌟 极其重要：每抓完一页，优雅停顿 300 毫秒
                    // 作用：模拟人类点击，防止频繁请求触发电商网站的 IP 封禁
                    Thread.sleep(300);
                }

            }

            long endTime = System.currentTimeMillis();
            return "✅ 大数据抓取引擎执行成功！耗时 " + ((endTime - startTime) / 1000) + " 秒，已从全网洗出 " + totalCrawlCount + " 条真实潮玩好物入库！";

        } catch (Exception e) {
            return "⚠️ 批量抓取中断，已入库 " + totalCrawlCount + " 条数据。原因: " + e.getMessage();
        }
    }

    // ==========================================
    // 传统 CRUD 接口：新增、修改、删除
    // ==========================================

    // 1. 新增商品
    @PostMapping("/add")
    public String addToy(@RequestBody ToyItem toyItem) {
        toyItem.setCreateTime(new java.util.Date());
        toyItem.setStatus(1); // 默认 1 为在售
        toyItemMapper.insert(toyItem);
        return "新增成功";
    }

    // 2. 修改商品
    @PutMapping("/update")
    public String updateToy(@RequestBody ToyItem toyItem) {
        toyItemMapper.updateById(toyItem);
        return "修改成功";
    }

    // 3. 删除商品 (物理删除)
    @DeleteMapping("/delete/{id}")
    public String deleteToy(@PathVariable Long id) {
        toyItemMapper.deleteById(id);
        return "删除成功";
    }

    // ==========================================
    // 🌟 算法引擎接口：获取协同过滤相似商品推荐
    // ==========================================
    @GetMapping("/recommend/similar")
    public List<ToyItem> getSimilarRecommend(@RequestParam Long itemId) {
        try {
            // 1. 优先尝试获取真实的 Python 协同过滤算法推荐结果
            List<ToyItem> list = toyItemMapper.getSimilarToys(itemId);

            // 2. 🌟 大厂兜底策略 (Fallback)：如果数据过于稀疏没算出来关联
            if (list == null || list.isEmpty()) {
                // 先查出当前商品属于哪个 IP 类别
                ToyItem currentItem = toyItemMapper.selectById(itemId);
                if (currentItem != null && currentItem.getIpSeries() != null) {
                    // 去主表里捞 6 件同 IP 类目的商品顶上去！
                    com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ToyItem> wrapper =
                            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();

                    wrapper.eq("ip_series", currentItem.getIpSeries())
                            .ne("id", itemId) // 排除当前商品自己
                            .last("LIMIT 6"); // 截取前 6 个

                    list = toyItemMapper.selectList(wrapper);
                }
            }
            return list != null ? list : java.util.Collections.emptyList();
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }

    // ==========================================
    // 🌟 获取商品的买家真实评价 (最多取前20条最新评论)
    // ==========================================
    @GetMapping("/comments")
    public List<com.example.trendytoybackend.entity.ToyComment> getItemComments(@RequestParam Long itemId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.trendytoybackend.entity.ToyComment> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();

        wrapper.eq("item_id", itemId)
                .orderByDesc("comment_time")
                .last("LIMIT 20"); // 分页或截取，防止把前端撑爆

        return toyCommentMapper.selectList(wrapper);


    }

    // ==========================================
    // 🌟 动态分类接口：获取左侧导航栏数据
    // ==========================================
    @GetMapping("/categories")
    public List<java.util.Map<String, Object>> getCategories() {
        return toyItemMapper.getCategoryStats();
    }
}