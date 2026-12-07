<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>仪表盘</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .summary-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 20px; }
        .metric { background: #fff; border-radius: 8px; padding: 18px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .metric .value { font-size: 24px; font-weight: 700; color: #3563e9; }
        .metric .name { font-size: 13px; color: #8a94a6; margin-top: 5px; }
        .dist-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
        .dist-panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .dist-panel h3 { margin: 0 0 16px; font-size: 15px; color: #2d3748; }
        .bar-line { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; font-size: 13px; }
        .bar-line .bar-label { width: 70px; color: #5a6573; }
        .bar-track { flex: 1; background: #f0f3f7; border-radius: 8px; height: 16px; overflow: hidden; }
        .bar-fill { height: 100%; background: linear-gradient(90deg, #3563e9, #6d8ff0); }
        .bar-count { width: 46px; text-align: right; color: #3563e9; font-weight: 600; }
    </style>
</head>
<body>
<h2>仪表盘</h2>

<div class="summary-grid">
    <div class="metric"><div class="value">${summary.userCount}</div><div class="name">用户总数</div></div>
    <div class="metric"><div class="value">${summary.articleCount}</div><div class="name">文章总数</div></div>
    <div class="metric"><div class="value">${summary.publishedArticleCount}</div><div class="name">已发布文章</div></div>
    <div class="metric"><div class="value">${summary.categoryCount}</div><div class="name">分类数量</div></div>
    <div class="metric"><div class="value">${summary.customerCount}</div><div class="name">客户总数</div></div>
    <div class="metric"><div class="value">${summary.dealCustomerCount}</div><div class="name">成交客户</div></div>
    <div class="metric"><div class="value">${summary.todayNewCustomerCount}</div><div class="name">今日新增客户</div></div>
    <div class="metric"><div class="value">${summary.pendingFollowUpCount}</div><div class="name">待跟进</div></div>
</div>

<div class="dist-row">
    <div class="dist-panel">
        <h3>文章状态分布</h3>
        <c:set var="maxArticle" value="1"/>
        <c:forEach items="${articleStatus}" var="item">
            <c:if test="${item.count > maxArticle}"><c:set var="maxArticle" value="${item.count}"/></c:if>
        </c:forEach>
        <c:forEach items="${articleStatus}" var="item">
            <div class="bar-line">
                <span class="bar-label"><c:out value="${item.statusLabel}"/></span>
                <div class="bar-track"><div class="bar-fill" style="width:${(item.count / maxArticle) * 100}%;"></div></div>
                <span class="bar-count">${item.count}</span>
            </div>
        </c:forEach>
        <c:if test="${empty articleStatus}"><p style="color:#98a2b0;">暂无数据</p></c:if>
    </div>

    <div class="dist-panel">
        <h3>客户等级分布</h3>
        <c:set var="maxCustomer" value="1"/>
        <c:forEach items="${customerLevel}" var="item">
            <c:if test="${item.count > maxCustomer}"><c:set var="maxCustomer" value="${item.count}"/></c:if>
        </c:forEach>
        <c:forEach items="${customerLevel}" var="item">
            <div class="bar-line">
                <span class="bar-label"><c:out value="${item.name}"/></span>
                <div class="bar-track"><div class="bar-fill" style="width:${(item.count / maxCustomer) * 100}%;"></div></div>
                <span class="bar-count">${item.count}</span>
            </div>
        </c:forEach>
        <c:if test="${empty customerLevel}"><p style="color:#98a2b0;">暂无数据</p></c:if>
    </div>
</div>
</body>
</html>
