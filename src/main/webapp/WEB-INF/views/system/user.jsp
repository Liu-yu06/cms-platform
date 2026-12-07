<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>用户管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .filter-bar { display: flex; gap: 12px; margin-bottom: 18px; flex-wrap: wrap; align-items: center; }
        .filter-bar input, .filter-bar select { padding: 8px 10px; border: 1px solid #d4dae3; border-radius: 5px; font-size: 13px; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; }
        .btn-primary { background: #3563e9; color: #fff; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 11px 10px; text-align: left; border-bottom: 1px solid #eef1f5; }
        th { background: #f8fafc; color: #5a6573; font-weight: 600; }
        tr:hover td { background: #fafcfe; }
        .tag-status { padding: 3px 10px; border-radius: 10px; font-size: 12px; }
        .status-on { background: #ecfdf5; color: #16a34a; }
        .status-off { background: #fef2f2; color: #dc2626; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
    .op-cell { white-space: nowrap; }
    .op-link { color: #3563e9; text-decoration: none; margin-right: 10px; font-size: 13px; }
    .op-link:hover { text-decoration: underline; }
    .op-danger { color: #dc2626; margin-right: 0; }
    </style>
</head>
<body>
<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">用户管理</h2>
        <span class="op-area">
            <a class="btn" style="background:#eef2f7;color:#4a5568;"
               href="${ctx}/api/export/users">导出</a>
            <cms:auth permission="system:user:delete"><button type="button" class="btn" style="background:#fef2f2;color:#dc2626;"
                    onclick="batchDeleteUsers()">批量删除</button></cms:auth>
            <cms:auth permission="system:user:add"><a class="btn btn-primary" href="${ctx}/system/users/new">+ 新增用户</a></cms:auth>
        </span>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/system/users">
        <input type="text" name="username" value="${query.username}" placeholder="账号">
        <input type="text" name="phone" value="${query.phone}" placeholder="手机号">
        <select name="status">
            <option value="">全部状态</option>
            <option value="1" ${query.status == 1 ? 'selected' : ''}>正常</option>
            <option value="0" ${query.status == 0 ? 'selected' : ''}>停用</option>
        </select>
        <button type="submit" class="btn btn-primary">查询</button>
    </form>

    <table>
        <thead>
        <tr>
            <th style="width:38px;"><input type="checkbox" id="checkAll" onclick="toggleAll(this)"></th>
            <th>ID</th>
            <th>账号</th>
            <th>昵称</th>
            <th>姓名</th>
            <th>手机号</th>
            <th>邮箱</th>
            <th>部门</th>
            <th>岗位</th>
            <th>状态</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="user">
            <tr>
                <td><input type="checkbox" class="row-check" value="${user.id}"></td>
                <td><c:out value="${user.id}"/></td>
                <td><c:out value="${user.username}"/></td>
                <td><c:out value="${user.nickname}"/></td>
                <td><c:out value="${user.realName}"/></td>
                <td><c:out value="${user.phone}"/></td>
                <td><c:out value="${user.email}"/></td>
                <td><c:out value="${user.department}"/></td>
                <td><c:out value="${user.position}"/></td>
                <td>
                    <span class="tag-status ${user.status == 1 ? 'status-on' : 'status-off'}">
                        <c:out value="${user.statusName}"/>
                    </span>
                </td>
                <td class="op-cell">
                    <a class="op-link" href="${ctx}/system/users/${user.id}/detail">详情</a>
                    <cms:auth permission="system:user:edit"><a class="op-link" href="${ctx}/system/users/${user.id}/edit">编辑</a></cms:auth>
                    <cms:auth permission="system:user:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteUser(${user.id})">删除</a></cms:auth>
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
                <a href="${ctx}/system/users?pageNum=${page.pageNum - 1}&username=${query.username}&phone=${query.phone}&status=${query.status}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/system/users?pageNum=${page.pageNum + 1}&username=${query.username}&phone=${query.phone}&status=${query.status}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 删除单个用户：确认后调用 DELETE 接口，成功则刷新列表。
     */
    function deleteUser(id) {
        if (!confirm('确定要删除该用户吗？此操作不可恢复。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/users/' + id, true);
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
     * 全选/取消全选：同步当前页所有行复选框。
     */
    function toggleAll(source) {
        var boxes = document.getElementsByClassName('row-check');
        for (var i = 0; i < boxes.length; i++) {
            boxes[i].checked = source.checked;
        }
    }

    /**
     * 收集勾选的用户 ID，调用批量删除接口。
     */
    function batchDeleteUsers() {
        var boxes = document.getElementsByClassName('row-check');
        var ids = [];
        for (var i = 0; i < boxes.length; i++) {
            if (boxes[i].checked) {
                ids.push(parseInt(boxes[i].value, 10));
            }
        }
        if (ids.length === 0) {
            alert('请先勾选要删除的用户');
            return;
        }
        if (!confirm('确定要删除选中的 ' + ids.length + ' 个用户吗？')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/users/batch', true);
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
