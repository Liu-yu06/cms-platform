<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>评论管理</title>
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
        .content-cell { max-width: 300px; color: #4a5568; }
        .status-label { padding: 3px 10px; border-radius: 10px; font-size: 12px; background: #f0f3f7; color: #5a6573; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
        .op-cell { white-space: nowrap; }
        .op-link { color: #3563e9; text-decoration: none; margin-right: 9px; font-size: 13px; }
        .op-link:hover { text-decoration: underline; }
        .op-warn { color: #d97706; }
        .op-danger { color: #dc2626; margin-right: 0; }
    </style>
</head>
<body>
<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;">评论管理</h2>
        <cms:auth permission="content:comment:delete"><button type="button" class="btn" style="background:#fef2f2;color:#dc2626;"
                onclick="batchDeleteComments()">批量删除</button></cms:auth>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/content/comments">
        <input type="text" name="nickname" value="${query.nickname}" placeholder="评论人">
        <input type="text" name="content" value="${query.content}" placeholder="评论内容">
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${query.status == 0 ? 'selected' : ''}>待审核</option>
            <option value="1" ${query.status == 1 ? 'selected' : ''}>已通过</option>
            <option value="2" ${query.status == 2 ? 'selected' : ''}>已拒绝</option>
        </select>
        <button type="submit" class="btn btn-primary">查询</button>
    </form>

    <table>
        <thead>
        <tr>
            <th style="width:38px;"><input type="checkbox" id="checkAll" onclick="toggleAll(this)"></th>
            <th>ID</th>
            <th>所属文章</th>
            <th>评论人</th>
            <th>评论内容</th>
            <th>点赞</th>
            <th>状态</th>
            <th>评论时间</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="comment">
            <tr>
                <td><input type="checkbox" class="row-check" value="${comment.id}"></td>
                <td><c:out value="${comment.id}"/></td>
                <td class="content-cell"><c:out value="${comment.articleTitle}"/></td>
                <td><c:out value="${comment.nickname}"/></td>
                <td class="content-cell"><c:out value="${comment.content}"/></td>
                <td><c:out value="${comment.likeCount}"/></td>
                <td><span class="status-label"><c:out value="${comment.statusLabel}"/></span></td>
                <td><fmt:formatDate value="${comment.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td class="op-cell">
                    <cms:auth permission="content:comment:audit"><a class="op-link" href="javascript:void(0);"
                       onclick="auditComment(${comment.id}, 1)">通过</a></cms:auth>
                    <cms:auth permission="content:comment:audit"><a class="op-link op-warn" href="javascript:void(0);"
                       onclick="auditComment(${comment.id}, 2)">驳回</a></cms:auth>
                    <cms:auth permission="content:comment:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteComment(${comment.id})">删除</a></cms:auth>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="9" style="text-align:center;color:#98a2b0;padding:30px;">暂无数据</td></tr>
        </c:if>
        </tbody>
    </table>

    <div class="pagination">
        <span class="total-info">共 ${page.total} 条，第 ${page.pageNum} / ${page.pages} 页</span>
        <c:choose>
            <c:when test="${page.pageNum > 1}">
                <a href="${ctx}/content/comments?pageNum=${page.pageNum - 1}&nickname=${query.nickname}&content=${query.content}&status=${query.status}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/content/comments?pageNum=${page.pageNum + 1}&nickname=${query.nickname}&content=${query.content}&status=${query.status}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 审核评论：auditResult 1 通过、2 驳回，调用审核接口后刷新。
     */
    function auditComment(id, auditResult) {
        var tip = auditResult === 1 ? '确定通过该评论吗？' : '确定驳回该评论吗？';
        if (!confirm(tip)) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/comments/' + id + '/audit', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '审核失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send(JSON.stringify({ auditResult: auditResult }));
    }

    /**
     * 删除评论：确认后调用 DELETE 接口。
     */
    function deleteComment(id) {
        if (!confirm('确定要删除该评论吗？')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/comments/' + id, true);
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
     * 批量删除评论：收集勾选 ID 后调用批量删除接口。
     */
    function batchDeleteComments() {
        var boxes = document.getElementsByClassName('row-check');
        var ids = [];
        for (var i = 0; i < boxes.length; i++) {
            if (boxes[i].checked) {
                ids.push(parseInt(boxes[i].value, 10));
            }
        }
        if (ids.length === 0) {
            alert('请先勾选要删除的评论');
            return;
        }
        if (!confirm('确定要删除选中的 ' + ids.length + ' 条评论吗？')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/comments/batch', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '批量删除失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send(JSON.stringify(ids));
    }
</script>
</body>
</html>
