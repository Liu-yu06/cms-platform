<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>操作日志</title>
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
        .method-badge { padding: 2px 8px; border-radius: 4px; font-size: 11px; background: #eef3ff; color: #3563e9; }
        .url-cell { max-width: 200px; color: #5a6573; font-family: Consolas, monospace; font-size: 12px; }
        .status-badge { padding: 3px 10px; border-radius: 10px; font-size: 12px; }
        .status-ok { background: #ecfdf5; color: #16a34a; }
        .status-fail { background: #fef2f2; color: #dc2626; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
        .op-cell { white-space: nowrap; }
        .op-link { color: #3563e9; text-decoration: none; margin-right: 10px; font-size: 13px; }
        .op-link:hover { text-decoration: underline; }
        .op-danger { color: #dc2626; margin-right: 0; }
        .btn-clean { background: #d97706; color: #fff; }
    </style>
</head>
<body>
<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">操作日志</h2>
        <span class="op-area">
            <a class="btn" style="background:#eef2f7;color:#4a5568;"
               href="${ctx}/api/export/operation-logs">导出</a>
            <cms:auth permission="monitor:operlog:delete"><button type="button" class="btn btn-clean" onclick="cleanLogs()">清空日志</button></cms:auth>
        </span>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/monitor/operation-logs">
        <input type="text" name="title" value="${query.title}" placeholder="模块标题">
        <input type="text" name="operUserName" value="${query.operUserName}" placeholder="操作人">
        <select name="requestMethod">
            <option value="">全部请求方式</option>
            <option value="GET" ${query.requestMethod == 'GET' ? 'selected' : ''}>GET</option>
            <option value="POST" ${query.requestMethod == 'POST' ? 'selected' : ''}>POST</option>
            <option value="PUT" ${query.requestMethod == 'PUT' ? 'selected' : ''}>PUT</option>
            <option value="DELETE" ${query.requestMethod == 'DELETE' ? 'selected' : ''}>DELETE</option>
        </select>
        <button type="submit" class="btn btn-primary">查询</button>
    </form>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>模块</th>
            <th>业务类型</th>
            <th>请求方式</th>
            <th>请求地址</th>
            <th>操作人</th>
            <th>IP</th>
            <th>耗时(ms)</th>
            <th>状态</th>
            <th>时间</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="log">
            <tr>
                <td><c:out value="${log.id}"/></td>
                <td><c:out value="${log.title}"/></td>
                <td><c:out value="${log.businessTypeName}"/></td>
                <td><span class="method-badge"><c:out value="${log.requestMethod}"/></span></td>
                <td class="url-cell"><c:out value="${log.requestUrl}"/></td>
                <td><c:out value="${log.operUserName}"/></td>
                <td><c:out value="${log.operIp}"/></td>
                <td><c:out value="${log.costTime}"/></td>
                <td>
                    <span class="status-badge ${log.status == 1 ? 'status-ok' : 'status-fail'}">
                        <c:out value="${log.statusName}"/>
                    </span>
                </td>
                <td><fmt:formatDate value="${log.createTime}" pattern="MM-dd HH:mm:ss"/></td>
                <td class="op-cell">
                    <cms:auth permission="monitor:operlog:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteLog(${log.id})">删除</a></cms:auth>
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
                <a href="${ctx}/monitor/operation-logs?pageNum=${page.pageNum - 1}&title=${query.title}&operUserName=${query.operUserName}&requestMethod=${query.requestMethod}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/monitor/operation-logs?pageNum=${page.pageNum + 1}&title=${query.title}&operUserName=${query.operUserName}&requestMethod=${query.requestMethod}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 删除单条操作日志。
     */
    function deleteLog(id) {
        if (!confirm('确定要删除该条日志吗？')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/operation-logs/' + id, true);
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
     * 清空全部操作日志：调用 clean 接口。
     */
    function cleanLogs() {
        if (!confirm('确定要清空全部操作日志吗？此操作不可恢复。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/operation-logs/clean', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '清空失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send();
    }
</script>
</body>
</html>
