<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>角色详情</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 680px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px 24px; }
        .detail-item { display: flex; flex-direction: column; }
        .detail-item.full { grid-column: 1 / 3; }
        .detail-item .k { font-size: 12px; color: #8a94a6; margin-bottom: 4px; }
        .detail-item .v { font-size: 14px; color: #2d3748; padding-bottom: 10px;
                          border-bottom: 1px solid #f0f3f7; }
        .perm-count { display: inline-block; background: #eef3ff; color: #3563e9;
                      border-radius: 11px; padding: 3px 12px; font-size: 12px; }
        .form-actions { margin-top: 22px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>角色详情</h2>
    <div class="detail-grid">
        <div class="detail-item"><span class="k">角色名称</span><span class="v">${roleDetail.roleName}</span></div>
        <div class="detail-item"><span class="k">角色编码</span><span class="v">${roleDetail.roleCode}</span></div>
        <div class="detail-item"><span class="k">显示排序</span><span class="v">${roleDetail.roleSort}</span></div>
        <div class="detail-item"><span class="k">状态</span><span class="v">${roleDetail.statusName}</span></div>
        <div class="detail-item full"><span class="k">已授权权限数量</span>
            <span class="v"><span class="perm-count">${fn:length(roleDetail.permissionIds)} 个权限节点</span></span>
        </div>
        <div class="detail-item full"><span class="k">备注</span><span class="v">${roleDetail.remark}</span></div>
    </div>
    <div class="form-actions">
        <button class="btn btn-cancel" onclick="window.location.href='${ctx}/system/roles'">返回列表</button>
    </div>
</div>
</body>
</html>
