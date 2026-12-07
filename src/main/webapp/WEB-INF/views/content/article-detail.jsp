<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>文章详情</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 28px; max-width: 900px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .article-title { font-size: 24px; margin: 0 0 12px; color: #1f2937; }
        .meta-row { display: flex; gap: 18px; flex-wrap: wrap; font-size: 13px; color: #8a94a6;
                    padding-bottom: 16px; border-bottom: 1px solid #eef1f5; margin-bottom: 20px; }
        .stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 20px; }
        .stat-box { background: #f8fafc; border-radius: 8px; padding: 14px; text-align: center; }
        .stat-box .num { font-size: 19px; font-weight: 700; color: #3563e9; }
        .stat-box .name { font-size: 12px; color: #8a94a6; margin-top: 3px; }
        .article-content { font-size: 15px; line-height: 1.9; color: #374151; white-space: pre-wrap; }
        .tag-chip { display: inline-block; background: #eef3ff; color: #3563e9; border-radius: 11px;
                    padding: 3px 12px; font-size: 12px; margin-right: 6px; }
        .form-actions { margin-top: 24px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h1 class="article-title">${articleDetail.title}</h1>
    <div class="meta-row">
        <span>作者：${articleDetail.authorName}</span>
        <span>分类：${articleDetail.categoryName}</span>
        <span>类型：${articleDetail.articleType == 1 ? '原创' : (articleDetail.articleType == 2 ? '转载' : '翻译')}</span>
        <span>状态：${articleDetail.status}</span>
    </div>

    <div class="stat-grid">
        <div class="stat-box"><div class="num">${articleDetail.viewCount}</div><div class="name">浏览量</div></div>
        <div class="stat-box"><div class="num">${articleDetail.commentCount}</div><div class="name">评论数</div></div>
        <div class="stat-box"><div class="num">${articleDetail.likeCount}</div><div class="name">点赞数</div></div>
        <div class="stat-box"><div class="num">${articleDetail.favoriteCount}</div><div class="name">收藏数</div></div>
    </div>

    <div>
        <c:forEach items="${articleDetail.tags}" var="tag">
            <span class="tag-chip">${tag.tagName}</span>
        </c:forEach>
    </div>

    <p style="color:#5a6573;background:#f8fafc;padding:14px;border-radius:8px;">${articleDetail.summary}</p>
    <div class="article-content">${articleDetail.content}</div>

    <div class="form-actions">
        <button class="btn btn-cancel" onclick="window.location.href='${ctx}/content/articles'">返回列表</button>
    </div>
</div>
</body>
</html>
