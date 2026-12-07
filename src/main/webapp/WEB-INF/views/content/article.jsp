<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>文章管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .filter-bar { display: flex; gap: 12px; margin-bottom: 18px; flex-wrap: wrap; }
        .filter-bar input, .filter-bar select { padding: 8px 10px; border: 1px solid #d4dae3; border-radius: 5px; font-size: 13px; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; }
        .btn-primary { background: #3563e9; color: #fff; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 11px 10px; text-align: left; border-bottom: 1px solid #eef1f5; }
        th { background: #f8fafc; color: #5a6573; font-weight: 600; }
        tr:hover td { background: #fafcfe; }
        .title-cell { max-width: 260px; }
        .badge { display: inline-block; padding: 2px 8px; border-radius: 9px; font-size: 11px; margin-right: 4px; }
        .badge-top { background: #fffbeb; color: #d97706; }
        .badge-rec { background: #eef3ff; color: #3563e9; }
        .status-label { padding: 3px 10px; border-radius: 10px; font-size: 12px; background: #f0f3f7; color: #5a6573; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
        .op-cell { white-space: nowrap; }
        .op-link { color: #3563e9; text-decoration: none; margin-right: 9px; font-size: 13px; }
        .op-link:hover { text-decoration: underline; }
        .op-danger { color: #dc2626; margin-right: 0; }
    </style>
</head>
<body>
<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">文章管理</h2>
        <span class="op-area">
            <cms:auth permission="content:article:publish"><button type="button" class="btn" style="background:#ecfdf5;color:#16a34a;"
                    onclick="batchPublish()">批量发布</button></cms:auth>
            <cms:auth permission="content:article:offline"><button type="button" class="btn" style="background:#fffbeb;color:#d97706;"
                    onclick="batchOffline()">批量下架</button></cms:auth>
            <cms:auth permission="content:article:delete"><button type="button" class="btn" style="background:#fef2f2;color:#dc2626;"
                    onclick="batchDelete()">批量删除</button></cms:auth>
            <a class="btn" style="background:#eef2f7;color:#4a5568;"
               href="${ctx}/api/export/articles">导出</a>
            <cms:auth permission="content:article:add"><a class="btn btn-primary" href="${ctx}/content/articles/new">+ 撰写文章</a></cms:auth>
        </span>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/content/articles">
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
            <th style="width:38px;"><input type="checkbox" id="checkAll" onclick="toggleAll(this)"></th>
            <th>ID</th>
            <th>标题</th>
            <th>分类</th>
            <th>作者</th>
            <th>浏览</th>
            <th>评论</th>
            <th>点赞</th>
            <th>标记</th>
            <th>状态</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="article">
            <tr>
                <td><input type="checkbox" class="row-check" value="${article.id}"></td>
                <td><c:out value="${article.id}"/></td>
                <td class="title-cell"><c:out value="${article.title}"/></td>
                <td><c:out value="${article.categoryName}"/></td>
                <td><c:out value="${article.authorName}"/></td>
                <td><c:out value="${article.viewCount}"/></td>
                <td><c:out value="${article.commentCount}"/></td>
                <td><c:out value="${article.likeCount}"/></td>
                <td>
                    <c:if test="${article.isTop == 1}"><span class="badge badge-top">置顶</span></c:if>
                    <c:if test="${article.isRecommend == 1}"><span class="badge badge-rec">推荐</span></c:if>
                </td>
                <td><span class="status-label"><c:out value="${article.statusLabel}"/></span></td>
                <td class="op-cell">
                    <a class="op-link" href="${ctx}/content/articles/${article.id}/detail">详情</a>
                    <cms:auth permission="content:article:edit"><a class="op-link" href="${ctx}/content/articles/${article.id}/edit">编辑</a></cms:auth>
                    <cms:auth permission="content:article:history"><a class="op-link" href="${ctx}/content/articles/${article.id}/history">历史</a></cms:auth>
                    <cms:auth permission="content:article:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteArticle(${article.id})">删除</a></cms:auth>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="11" style="text-align:center;color:#98a2b0;padding:30px;">暂无数据</td></tr>
        </c:if>
        </tbody>
    </table>

    <div class="pagination">
        <span class="total-info">共 ${page.total} 条，第 ${page.pageNum} / ${page.pages} 页</span>
        <c:choose>
            <c:when test="${page.pageNum > 1}">
                <a href="${ctx}/content/articles?pageNum=${page.pageNum - 1}&title=${query.title}&authorName=${query.authorName}&status=${query.status}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/content/articles?pageNum=${page.pageNum + 1}&title=${query.title}&authorName=${query.authorName}&status=${query.status}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 删除单篇文章：确认后调用 DELETE 接口，成功后刷新。
     */
    function deleteArticle(id) {
        if (!confirm('确定要删除该文章吗？关联标签与评论将一并处理。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/articles/' + id, true);
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '删除失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send();
    }

    /**
     * 全选/取消全选。
     */
    function toggleAll(source) {
        var boxes = document.getElementsByClassName('row-check');
        for (var i = 0; i < boxes.length; i++) {
            boxes[i].checked = source.checked;
        }
    }

    /**
     * 收集勾选的文章 ID。
     *
     * @return ID 数组，未勾选时为空数组
     */
    function collectIds() {
        var boxes = document.getElementsByClassName('row-check');
        var ids = [];
        for (var i = 0; i < boxes.length; i++) {
            if (boxes[i].checked) {
                ids.push(parseInt(boxes[i].value, 10));
            }
        }
        return ids;
    }

    /**
     * 发送批量操作请求。
     *
     * @param method 请求方式 POST 或 DELETE
     * @param url    接口地址
     * @param tip    确认提示
     */
    function sendBatch(method, url, tip) {
        var ids = collectIds();
        if (ids.length === 0) {
            alert('请先勾选要操作的文章');
            return;
        }
        if (!confirm(tip)) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open(method, url, true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '批量操作失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send(JSON.stringify({ ids: ids }));
    }

    /** 批量发布 */
    function batchPublish() {
        sendBatch('POST', '${ctx}/api/articles/batch-publish', '确定批量发布选中的文章吗？');
    }

    /** 批量下架 */
    function batchOffline() {
        sendBatch('POST', '${ctx}/api/articles/batch-offline', '确定批量下架选中的文章吗？');
    }

    /** 批量删除 */
    function batchDelete() {
        sendBatch('DELETE', '${ctx}/api/articles/batch', '确定批量删除选中的文章吗？');
    }
</script>
</body>
</html>
