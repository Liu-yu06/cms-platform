<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${scopeType}下的文章</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .scope-head { display: flex; justify-content: space-between; align-items: center; margin: 0 0 14px; }
        .scope-title { font-size: 17px; font-weight: 600; color: #2d3748; }
        .scope-title em { font-style: normal; color: #3563e9; }
        .scope-meta { background: #eef3ff; color: #244bc4; border-radius: 6px; padding: 9px 14px; font-size: 13px; margin-bottom: 16px; }
        .scope-meta b { color: #244bc4; }
        .filter-bar { display: flex; gap: 12px; margin-bottom: 18px; flex-wrap: wrap; }
        .filter-bar input, .filter-bar select { padding: 8px 10px; border: 1px solid #d4dae3; border-radius: 5px; font-size: 13px; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; text-decoration: none; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-plain { background: #eef2f7; color: #4a5568; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 11px 10px; text-align: left; border-bottom: 1px solid #eef1f5; }
        th { background: #f8fafc; color: #5a6573; font-weight: 600; }
        tr:hover td { background: #fafcfe; }
        .title-cell { max-width: 320px; color: #3563e9; text-decoration: none; }
        .title-cell:hover { text-decoration: underline; }
        .badge { display: inline-block; padding: 2px 8px; border-radius: 9px; font-size: 11px; margin-right: 4px; }
        .badge-top { background: #fffbeb; color: #d97706; }
        .badge-rec { background: #eef3ff; color: #3563e9; }
        .status-label { padding: 3px 10px; border-radius: 10px; font-size: 12px; background: #f0f3f7; color: #5a6573; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
        .empty-tip { color: #98a2b0; padding: 34px; text-align: center; }
    </style>
</head>
<body>
<div class="panel">
    <div class="scope-head">
        <span class="scope-title">${scopeType == '分类' ? '分类' : '标签'}「<em><c:out value="${scopeName}"/></em>」下的文章</span>
        <a class="btn btn-plain" href="${ctx}${backUrl}">返回${scopeType}列表</a>
    </div>

    <c:choose>
        <c:when test="${empty scopeName}">
            <div class="empty-tip">该${scopeType}不存在或已被删除，无法查看其关联文章。</div>
        </c:when>
        <c:otherwise>
            <div class="scope-meta">
                当前范围：${scopeType} <b><c:out value="${scopeName}"/></b>（ID：${scopeId}），
                共 <b>${page.total}</b> 篇文章。
                <c:if test="${scopeType == '分类'}">统计范围包含该分类及其全部子分类。</c:if>
            </div>

            <form class="filter-bar" method="get" action="${ctx}${scopeType == '分类' ? '/content/categories/' : '/content/tags/'}${scopeId}/articles">
                <input type="text" name="title" value="${query.title}" placeholder="文章标题">
                <input type="text" name="authorName" value="${query.authorName}" placeholder="作者">
                <select name="status">
                    <option value="">全部状态</option>
                    <option value="0" ${query.status == 0 ? 'selected' : ''}>草稿</option>
                    <option value="1" ${query.status == 1 ? 'selected' : ''}>待审核</option>
                    <option value="2" ${query.status == 2 ? 'selected' : ''}>已发布</option>
                    <option value="3" ${query.status == 3 ? 'selected' : ''}>已驳回</option>
                    <option value="4" ${query.status == 4 ? 'selected' : ''}>已下架</option>
                </select>
                <button type="submit" class="btn btn-primary">查询</button>
            </form>

            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>标题</th>
                    <th>分类</th>
                    <th>作者</th>
                    <th>发布时间</th>
                    <th>浏览</th>
                    <th>评论</th>
                    <th>点赞</th>
                    <th>标记</th>
                    <th>状态</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${page.list}" var="article">
                    <tr>
                        <td><c:out value="${article.id}"/></td>
                        <td><a class="title-cell" href="${ctx}/content/articles/${article.id}/detail"><c:out value="${article.title}"/></a></td>
                        <td><c:out value="${article.categoryName}"/></td>
                        <td><c:out value="${article.authorName}"/></td>
                        <td>
                            <fmt:formatDate value="${article.publishTime}" pattern="yyyy-MM-dd HH:mm"
                                            var="publishText"/>
                            <c:out value="${empty publishText ? '-' : publishText}"/>
                        </td>
                        <td><c:out value="${article.viewCount}"/></td>
                        <td><c:out value="${article.commentCount}"/></td>
                        <td><c:out value="${article.likeCount}"/></td>
                        <td>
                            <c:if test="${article.isTop == 1}"><span class="badge badge-top">置顶</span></c:if>
                            <c:if test="${article.isRecommend == 1}"><span class="badge badge-rec">推荐</span></c:if>
                        </td>
                        <td><span class="status-label"><c:out value="${article.statusLabel}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <c:if test="${empty page.list}">
                <div class="empty-tip">该${scopeType}下暂无符合条件的文章</div>
            </c:if>

            <div class="pagination">
                <span class="total-info">共 ${page.total} 条，第 ${page.pageNum} / ${page.pages} 页</span>
                <c:choose>
                    <c:when test="${page.pageNum > 1}">
                        <a href="${ctx}${scopeType == '分类' ? '/content/categories/' : '/content/tags/'}${scopeId}/articles?pageNum=${page.pageNum - 1}&title=${query.title}&authorName=${query.authorName}&status=${query.status}">上一页</a>
                    </c:when>
                    <c:otherwise><span class="disabled">上一页</span></c:otherwise>
                </c:choose>
                <span class="current">${page.pageNum}</span>
                <c:choose>
                    <c:when test="${page.pageNum < page.pages}">
                        <a href="${ctx}${scopeType == '分类' ? '/content/categories/' : '/content/tags/'}${scopeId}/articles?pageNum=${page.pageNum + 1}&title=${query.title}&authorName=${query.authorName}&status=${query.status}">下一页</a>
                    </c:when>
                    <c:otherwise><span class="disabled">下一页</span></c:otherwise>
                </c:choose>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
