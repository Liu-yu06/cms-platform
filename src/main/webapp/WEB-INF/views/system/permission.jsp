<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>权限管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .tree-dir { border: 1px solid #e6ebf2; border-radius: 8px; margin-bottom: 16px; overflow: hidden; }
        .dir-head { background: #eef3ff; padding: 12px 16px; font-weight: 600; color: #3563e9; }
        .menu-block { padding: 10px 16px 14px 26px; border-top: 1px solid #f0f3f7; }
        .menu-name { font-size: 14px; color: #374151; font-weight: 600; margin-bottom: 8px; }
        .btn-list { display: flex; flex-wrap: wrap; gap: 8px; }
        .btn-node { background: #f6f8fb; border: 1px solid #e2e8f0; border-radius: 5px; padding: 5px 11px; font-size: 12px; color: #5a6573; }
        .code-text { color: #8a94a6; font-family: Consolas, monospace; }
        .empty-tip { color: #98a2b0; padding: 24px; text-align: center; }
        .op-link { color: #3563e9; text-decoration: none; margin-left: 9px; font-size: 12px; }
        .op-link:hover { text-decoration: underline; }
        .op-danger { color: #dc2626; }
        .op-area { white-space: nowrap; }
        .head-flex { display: flex; justify-content: space-between; align-items: center; }
        .btn-add { background: #3563e9; color: #fff; padding: 8px 16px; border-radius: 5px;
                   text-decoration: none; font-size: 13px; }
    </style>
</head>
<body>
<div class="panel">
    <div class="head-flex" style="margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">权限管理（目录 / 菜单 / 按钮三级树）</h2>
        <cms:auth permission="system:permission:add"><a class="btn-add" href="${ctx}/system/permissions/new">+ 新增节点</a></cms:auth>
    </div>

    <c:forEach items="${permissionTree}" var="dir">
        <div class="tree-dir">
            <div class="dir-head head-flex">
                <span>
                    <c:out value="${dir.permissionName}"/>
                    <span class="code-text">（<c:out value="${dir.permissionCode}"/>）</span>
                </span>
                <span class="op-area">
                    <cms:auth permission="system:permission:edit"><a class="op-link" href="${ctx}/system/permissions/${dir.id}/edit">编辑</a></cms:auth>
                    <cms:auth permission="system:permission:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deletePermission(${dir.id})">删除</a></cms:auth>
                </span>
            </div>
            <c:forEach items="${dir.children}" var="menu">
                <div class="menu-block">
                    <div class="menu-name head-flex">
                        <span>
                            <c:out value="${menu.permissionName}"/>
                            <span class="code-text">/ <c:out value="${menu.permissionCode}"/></span>
                        </span>
                        <span class="op-area">
                            <cms:auth permission="system:permission:edit"><a class="op-link" href="${ctx}/system/permissions/${menu.id}/edit">编辑</a></cms:auth>
                            <cms:auth permission="system:permission:delete"><a class="op-link op-danger" href="javascript:void(0);"
                               onclick="deletePermission(${menu.id})">删除</a></cms:auth>
                        </span>
                    </div>
                    <div class="btn-list">
                        <c:forEach items="${menu.children}" var="btn">
                            <span class="btn-node">
                                <c:out value="${btn.permissionName}"/>
                                <span class="code-text">：<c:out value="${btn.permissionCode}"/></span>
                                <cms:auth permission="system:permission:edit"><a class="op-link" href="${ctx}/system/permissions/${btn.id}/edit">编辑</a></cms:auth>
                                <cms:auth permission="system:permission:delete"><a class="op-link op-danger" href="javascript:void(0);"
                                   onclick="deletePermission(${btn.id})">删除</a></cms:auth>
                            </span>
                        </c:forEach>
                        <c:if test="${empty menu.children}">
                            <span class="btn-node">无按钮节点</span>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:forEach>

    <c:if test="${empty permissionTree}">
        <div class="empty-tip">暂无权限数据</div>
    </c:if>
</div>
<script>
    /**
     * 删除权限节点：含子节点时后端会一并处理，前端先确认。
     */
    function deletePermission(id) {
        if (!confirm('确定要删除该权限节点吗？其下级节点将一并删除。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/permissions/' + id, true);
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
</script>
</body>
</html>
