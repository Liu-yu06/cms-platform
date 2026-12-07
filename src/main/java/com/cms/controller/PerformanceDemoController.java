package com.cms.controller;

import com.cms.annotation.RateLimit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.Result;
import com.cms.entity.Article;
import com.cms.entity.Category;
import com.cms.mapper.ArticleMapper;
import com.cms.mapper.CategoryMapper;
import com.cms.vo.ArticleListVO;
import com.cms.vo.N1CompareVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * N+1 查询问题对照接口。
 * <p>
 * 用同一份文章数据演示两种写法：
 * <ul>
 *   <li>before：先查文章列表，再逐条按分类 ID 查询分类名称，SQL 条数为 1 + N；</li>
 *   <li>after：文章与分类一条 LEFT JOIN 取回，SQL 条数恒为 1。</li>
 * </ul>
 * 接口仅用于教学演示与性能对比，返回每次执行的 SQL 条数与服务端耗时。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/test/n1")
@RequiresPermission("monitor:dashboard:list")
public class PerformanceDemoController {

    /** 单次最多参与对比的文章数 */
    private static final int MAX_LIMIT = 100;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 优化前：循环单查分类（1 + N 条 SQL）。
     *
     * @param limit 参与对比的文章数
     * @return 对照结果
     */
    @GetMapping("/before")
    @RateLimit(time = 60, count = 120, limitType = RateLimit.LimitType.IP)
    public Result<N1CompareVO> before(@RequestParam(value = "limit", defaultValue = "20") int limit) {
        int size = normalize(limit);
        long start = System.currentTimeMillis();
        List<Article> articles = articleMapper.selectPage(new Page<Article>(1, size), null).getRecords();
        List<ArticleListVO> rows = new ArrayList<>();
        // 问题所在：每篇文章都发起一次分类查询
        for (Article article : articles) {
            Category category = categoryMapper.selectById(article.getCategoryId());
            ArticleListVO row = new ArticleListVO();
            row.setId(article.getId());
            row.setTitle(article.getTitle());
            row.setCategoryId(article.getCategoryId());
            row.setCategoryName(category == null ? null : category.getCategoryName());
            rows.add(row);
        }
        return Result.success(build("循环单查分类（优化前）", rows, 1 + rows.size(), start));
    }

    /**
     * 优化后：一条 LEFT JOIN 取回（恒为 1 条 SQL）。
     *
     * @param limit 参与对比的文章数
     * @return 对照结果
     */
    @GetMapping("/after")
    @RateLimit(time = 60, count = 120, limitType = RateLimit.LimitType.IP)
    public Result<N1CompareVO> after(@RequestParam(value = "limit", defaultValue = "20") int limit) {
        int size = normalize(limit);
        long start = System.currentTimeMillis();
        List<ArticleListVO> rows = articleMapper.selectArticleCategoryList(size);
        return Result.success(build("关联查询一次取回（优化后）", rows, 1, start));
    }

    /**
     * 组装对照结果。
     */
    private N1CompareVO build(String strategy, List<ArticleListVO> rows, int sqlCount, long start) {
        N1CompareVO vo = new N1CompareVO();
        vo.setStrategy(strategy);
        vo.setArticleCount(rows.size());
        vo.setSqlCount(sqlCount);
        vo.setCostMillis(System.currentTimeMillis() - start);
        vo.setRows(rows);
        return vo;
    }

    /**
     * 将条数限制在 1 到 {@link #MAX_LIMIT} 之间。
     */
    private int normalize(int limit) {
        if (limit <= 0) {
            return 1;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
