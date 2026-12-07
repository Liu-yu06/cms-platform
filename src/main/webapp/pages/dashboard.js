/* =====================================================================
   仪表盘：汇总统计、文章状态分布、分类文章条形图、客户等级分布、
   近期文章与近期操作日志。纯原生 DOM 渲染，不引入图表库。
   ===================================================================== */
(function () {
    'use strict';

    var escapeHtml = window.CmsCommon.escapeHtml;
    var formatDate = window.CmsCommon.formatDate;

    /** 文章状态字典，与后端 ArticleStatusEnum 保持一致 */
    var ARTICLE_STATUS = [
        { code: 0, label: '草稿', color: '#94a3b8' },
        { code: 1, label: '待审核', color: '#d97706' },
        { code: 2, label: '已发布', color: '#16a34a' },
        { code: 3, label: '审核驳回', color: '#dc2626' },
        { code: 4, label: '已下架', color: '#0284c7' }
    ];

    /** 客户等级字典，与后端 CustomerLevelEnum 保持一致 */
    var CUSTOMER_LEVEL = [
        { code: 1, label: '普通客户', color: '#94a3b8' },
        { code: 2, label: '银卡客户', color: '#0284c7' },
        { code: 3, label: '金卡客户', color: '#3563e9' },
        { code: 4, label: '铂金客户', color: '#d97706' },
        { code: 5, label: '钻石客户', color: '#dc2626' }
    ];

    /**
     * 渲染条形图。
     * @param {string} containerId 容器元素 id
     * @param {Array} items 数据项 [{label, value, color}]
     */
    function renderBarChart(containerId, items) {
        var container = document.getElementById(containerId);
        if (!container) {
            return;
        }
        if (!items || items.length === 0) {
            container.innerHTML = '<div class="empty-tip">暂无数据</div>';
            return;
        }
        var max = 0;
        items.forEach(function (item) {
            if (Number(item.value) > max) {
                max = Number(item.value);
            }
        });
        if (max <= 0) {
            max = 1;
        }
        var html = '';
        items.forEach(function (item) {
            var percent = Math.round(Number(item.value) / max * 100);
            var color = item.color || '#14b8a6';
            html += '<div class="bar-row">'
                + '<span class="bar-label">' + escapeHtml(item.label) + '</span>'
                + '<span class="bar-track"><span class="bar-fill" style="width:' + percent + '%;background:' + color + ';"></span></span>'
                + '<span class="bar-value">' + escapeHtml(item.value) + '</span>'
                + '</div>';
        });
        container.innerHTML = html;
    }

    /** 加载顶部四张统计卡片 */
    function loadSummary() {
        window.CmsRequest.get('/api/dashboard/summary').then(function (result) {
            var data = result.data || {};
            document.getElementById('stat-article-total').textContent = data.articleTotal != null ? data.articleTotal : 0;
            document.getElementById('stat-article-published').textContent = data.articlePublished != null ? data.articlePublished : 0;
            document.getElementById('stat-customer-total').textContent = data.customerTotal != null ? data.customerTotal : 0;
            document.getElementById('stat-view-total').textContent = data.viewTotal != null ? data.viewTotal : 0;

            var articleTrendEl = document.getElementById('stat-article-trend');
            if (data.articleTrendPercent != null) {
                articleTrendEl.textContent = '较昨日 ' + (data.articleTrendPercent >= 0 ? '+' : '') + data.articleTrendPercent + '%';
                articleTrendEl.className = 'stat-trend' + (data.articleTrendPercent < 0 ? ' down' : '');
            }
            var publishTrendEl = document.getElementById('stat-publish-trend');
            if (data.publishTrendPercent != null) {
                publishTrendEl.textContent = '较昨日 ' + (data.publishTrendPercent >= 0 ? '+' : '') + data.publishTrendPercent + '%';
                publishTrendEl.className = 'stat-trend' + (data.publishTrendPercent < 0 ? ' down' : '');
            }
            var customerTrendEl = document.getElementById('stat-customer-trend');
            if (data.customerTrendPercent != null) {
                customerTrendEl.textContent = '较昨日 ' + (data.customerTrendPercent >= 0 ? '+' : '') + data.customerTrendPercent + '%';
                customerTrendEl.className = 'stat-trend' + (data.customerTrendPercent < 0 ? ' down' : '');
            }
            var viewTrendEl = document.getElementById('stat-view-trend');
            if (data.viewTrendPercent != null) {
                viewTrendEl.textContent = '较昨日 ' + (data.viewTrendPercent >= 0 ? '+' : '') + data.viewTrendPercent + '%';
                viewTrendEl.className = 'stat-trend' + (data.viewTrendPercent < 0 ? ' down' : '');
            }
        }).catch(function () {
            // 请求失败时保留占位符，不打断其它图表加载
        });
    }

    /** 加载文章状态分布条形图 */
    function loadArticleStatus() {
        window.CmsRequest.get('/api/dashboard/article-status').then(function (result) {
            var list = result.data || [];
            var map = {};
            list.forEach(function (item) {
                map[item.status] = item.count;
            });
            var items = ARTICLE_STATUS.map(function (s) {
                return { label: s.label, value: map[s.code] || 0, color: s.color };
            });
            renderBarChart('article-status-chart', items);
        }).catch(function () {
            document.getElementById('article-status-chart').innerHTML = '<div class="empty-tip">数据加载失败</div>';
        });
    }

    /** 加载客户等级分布条形图 */
    function loadCustomerLevel() {
        window.CmsRequest.get('/api/dashboard/customer-level').then(function (result) {
            var list = result.data || [];
            var map = {};
            list.forEach(function (item) {
                map[item.level] = item.count;
            });
            var items = CUSTOMER_LEVEL.map(function (s) {
                return { label: s.label, value: map[s.code] || 0, color: s.color };
            });
            renderBarChart('customer-level-chart', items);
        }).catch(function () {
            document.getElementById('customer-level-chart').innerHTML = '<div class="empty-tip">数据加载失败</div>';
        });
    }

    /** 加载各分类文章数量条形图 */
    function loadCategoryArticles() {
        window.CmsRequest.get('/api/dashboard/category-articles').then(function (result) {
            var list = result.data || [];
            var items = list.map(function (item) {
                return { label: item.categoryName || '未分类', value: item.articleCount || 0, color: '#14b8a6' };
            });
            renderBarChart('category-article-chart', items);
        }).catch(function () {
            document.getElementById('category-article-chart').innerHTML = '<div class="empty-tip">数据加载失败</div>';
        });
    }

    /** 渲染近期文章列表 */
    function renderRecentArticles(list) {
        var container = document.getElementById('recent-articles');
        if (!list || list.length === 0) {
            container.innerHTML = '<li class="empty-tip">暂无文章</li>';
            return;
        }
        var html = '';
        list.forEach(function (article) {
            var statusBadge = window.CmsCommon.renderDict('articleStatus', article.status);
            html += '<li>'
                + '<span class="mini-title" title="' + escapeHtml(article.title) + '">'
                + escapeHtml(article.title) + '</span>'
                + statusBadge
                + '<span class="text-muted" style="margin-left:10px;min-width:140px;text-align:right;">'
                + escapeHtml(formatDate(article.createTime)) + '</span>'
                + '</li>';
        });
        container.innerHTML = html;
    }

    /** 渲染近期操作日志列表 */
    function renderRecentLogs(list) {
        var container = document.getElementById('recent-logs');
        if (!list || list.length === 0) {
            container.innerHTML = '<li class="empty-tip">暂无日志</li>';
            return;
        }
        var html = '';
        list.forEach(function (log) {
            html += '<li>'
                + '<span class="mini-title" title="' + escapeHtml(log.title || log.operUserName) + '">'
                + escapeHtml(log.operUserName || '-') + ' / ' + escapeHtml(log.title || '操作') + '</span>'
                + '<span class="text-muted" style="margin-left:10px;min-width:140px;text-align:right;">'
                + escapeHtml(formatDate(log.createTime)) + '</span>'
                + '</li>';
        });
        container.innerHTML = html;
    }

    /** 并行加载近期文章与日志 */
    function loadRecent() {
        window.CmsRequest.get('/api/dashboard/recent-articles').then(function (result) {
            renderRecentArticles(result.data || []);
        }).catch(function () {
            document.getElementById('recent-articles').innerHTML = '<li class="empty-tip">加载失败</li>';
        });
        window.CmsRequest.get('/api/dashboard/recent-logs').then(function (result) {
            renderRecentLogs(result.data || []);
        }).catch(function () {
            document.getElementById('recent-logs').innerHTML = '<li class="empty-tip">加载失败</li>';
        });
    }

    /** 页面初始化：并行拉取全部统计接口 */
    function init() {
        loadSummary();
        loadArticleStatus();
        loadCustomerLevel();
        loadCategoryArticles();
        loadRecent();
    }

    document.addEventListener('DOMContentLoaded', init);
})();
