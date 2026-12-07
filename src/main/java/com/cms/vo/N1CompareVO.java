package com.cms.vo;

import java.io.Serializable;
import java.util.List;

/**
 * N+1 问题对照结果 VO。
 * <p>
 * 同时返回两种写法在相同数据量下的查询次数与耗时，供课程设计演示与报告引用。
 *
 * @author cms-content
 */
public class N1CompareVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 查询策略说明 */
    private String strategy;

    /** 参与对比的文章数量 */
    private Integer articleCount;

    /** 该写法执行的 SQL 条数（按代码路径统计） */
    private Integer sqlCount;

    /** 服务端执行耗时（毫秒） */
    private Long costMillis;

    /** 查询结果 */
    private List<ArticleListVO> rows;

    public String getStrategy() {
        return strategy;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }

    public Integer getSqlCount() {
        return sqlCount;
    }

    public void setSqlCount(Integer sqlCount) {
        this.sqlCount = sqlCount;
    }

    public Long getCostMillis() {
        return costMillis;
    }

    public void setCostMillis(Long costMillis) {
        this.costMillis = costMillis;
    }

    public List<ArticleListVO> getRows() {
        return rows;
    }

    public void setRows(List<ArticleListVO> rows) {
        this.rows = rows;
    }
}
