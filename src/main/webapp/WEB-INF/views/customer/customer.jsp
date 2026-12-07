<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>客户管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .stat-row { display: grid; grid-template-columns: repeat(5, 1fr); gap: 14px; margin-bottom: 18px; }
        .stat-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .stat-card .num { font-size: 22px; font-weight: 700; color: #3563e9; }
        .stat-card .label { font-size: 12px; color: #8a94a6; margin-top: 4px; }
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
        .level-badge { padding: 3px 10px; border-radius: 10px; font-size: 12px; background: #eef3ff; color: #3563e9; }
        .status-badge { padding: 3px 10px; border-radius: 10px; font-size: 12px; background: #f0f3f7; color: #5a6573; }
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
<div class="stat-row">
    <div class="stat-card"><div class="num">${stats.totalCount}</div><div class="label">客户总数</div></div>
    <div class="stat-card"><div class="num">${stats.potentialCount}</div><div class="label">潜在客户</div></div>
    <div class="stat-card"><div class="num">${stats.intentionCount}</div><div class="label">意向客户</div></div>
    <div class="stat-card"><div class="num">${stats.dealCount}</div><div class="label">成交客户</div></div>
    <div class="stat-card"><div class="num">${stats.lostCount}</div><div class="label">流失客户</div></div>
</div>

<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">客户管理</h2>
        <span class="op-area">
            <cms:auth permission="customer:customer:delete"><button type="button" class="btn" style="background:#fef2f2;color:#dc2626;"
                    onclick="batchDelete()">批量删除</button></cms:auth>
            <a class="btn" style="background:#eef2f7;color:#4a5568;"
               href="${ctx}/api/export/customers">导出</a>
            <cms:auth permission="customer:customer:add"><a class="btn btn-primary" href="${ctx}/customer/customers/new">+ 新增客户</a></cms:auth>
        </span>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/customer/customers">
        <input type="text" name="customerName" value="${query.customerName}" placeholder="客户名称">
        <input type="text" name="companyName" value="${query.companyName}" placeholder="公司名称">
        <input type="text" name="contactPerson" value="${query.contactPerson}" placeholder="联系人">
        <select name="level">
            <option value="">全部等级</option>
            <option value="1" ${query.level == 1 ? 'selected' : ''}>潜在</option>
            <option value="2" ${query.level == 2 ? 'selected' : ''}>意向</option>
            <option value="3" ${query.level == 3 ? 'selected' : ''}>成交</option>
            <option value="4" ${query.level == 4 ? 'selected' : ''}>流失</option>
        </select>
        <button type="submit" class="btn btn-primary">查询</button>
    </form>

    <table>
        <thead>
        <tr>
            <th style="width:38px;"><input type="checkbox" id="checkAll" onclick="toggleAll(this)"></th>
            <th>ID</th>
            <th>客户名称</th>
            <th>公司</th>
            <th>联系人</th>
            <th>手机</th>
            <th>等级</th>
            <th>来源</th>
            <th>负责人</th>
            <th>状态</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="customer">
            <tr>
                <td><input type="checkbox" class="row-check" value="${customer.id}"></td>
                <td><c:out value="${customer.id}"/></td>
                <td><c:out value="${customer.customerName}"/></td>
                <td><c:out value="${customer.companyName}"/></td>
                <td><c:out value="${customer.contactPerson}"/></td>
                <td><c:out value="${customer.phone}"/></td>
                <td><span class="level-badge"><c:out value="${customer.levelName}"/></span></td>
                <td><c:out value="${customer.sourceName}"/></td>
                <td><c:out value="${customer.ownerName}"/></td>
                <td><span class="status-badge"><c:out value="${customer.statusName}"/></span></td>
                <td class="op-cell">
                    <a class="op-link" href="${ctx}/customer/customers/${customer.id}/detail">详情</a>
                    <cms:auth permission="customer:customer:edit"><a class="op-link" href="${ctx}/customer/customers/${customer.id}/edit">编辑</a></cms:auth>
                    <cms:auth permission="customer:customer:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteCustomer(${customer.id})">删除</a></cms:auth>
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
                <a href="${ctx}/customer/customers?pageNum=${page.pageNum - 1}&customerName=${query.customerName}&companyName=${query.companyName}&contactPerson=${query.contactPerson}&level=${query.level}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/customer/customers?pageNum=${page.pageNum + 1}&customerName=${query.customerName}&companyName=${query.companyName}&contactPerson=${query.contactPerson}&level=${query.level}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 删除客户：确认后调用 DELETE 接口，跟进记录将一并处理。
     */
    function deleteCustomer(id) {
        if (!confirm('确定要删除该客户吗？关联的跟进记录将一并处理。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/customers/' + id, true);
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
     * 批量删除客户：收集勾选 ID 后调用批量删除接口。
     */
    function batchDelete() {
        var boxes = document.getElementsByClassName('row-check');
        var ids = [];
        for (var i = 0; i < boxes.length; i++) {
            if (boxes[i].checked) {
                ids.push(parseInt(boxes[i].value, 10));
            }
        }
        if (ids.length === 0) {
            alert('请先勾选要删除的客户');
            return;
        }
        if (!confirm('确定要删除选中的 ' + ids.length + ' 个客户吗？')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/customers/batch', true);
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
        request.send(JSON.stringify({ ids: ids }));
    }
</script>
</body>
</html>
