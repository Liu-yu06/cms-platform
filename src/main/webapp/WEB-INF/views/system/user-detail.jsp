<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>用户详情</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 760px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px 24px; }
        .detail-item { display: flex; flex-direction: column; }
        .detail-item.full { grid-column: 1 / 3; }
        .detail-item .k { font-size: 12px; color: #8a94a6; margin-bottom: 4px; }
        .detail-item .v { font-size: 14px; color: #2d3748; padding-bottom: 10px;
                          border-bottom: 1px solid #f0f3f7; }
        .role-chip { display: inline-block; background: #eef3ff; color: #3563e9;
                     border-radius: 11px; padding: 3px 12px; font-size: 12px; margin-right: 6px; }
        .form-actions { margin-top: 22px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>用户详情</h2>
    <div class="detail-grid">
        <div class="detail-item"><span class="k">登录账号</span><span class="v">${userDetail.username}</span></div>
        <div class="detail-item"><span class="k">昵称</span><span class="v">${userDetail.nickname}</span></div>
        <div class="detail-item"><span class="k">真实姓名</span><span class="v">${userDetail.realName}</span></div>
        <div class="detail-item"><span class="k">性别</span><span class="v">${userDetail.genderName}</span></div>
        <div class="detail-item"><span class="k">手机号</span><span class="v">${userDetail.phone}</span></div>
        <div class="detail-item"><span class="k">邮箱</span><span class="v">${userDetail.email}</span></div>
        <div class="detail-item"><span class="k">所属部门</span><span class="v">${userDetail.department}</span></div>
        <div class="detail-item"><span class="k">岗位</span><span class="v">${userDetail.position}</span></div>
        <div class="detail-item full"><span class="k">已分配角色</span>
            <span class="v">
                <c:forEach items="${userDetail.roleNames}" var="roleName">
                    <span class="role-chip">${roleName}</span>
                </c:forEach>
                <c:if test="${empty userDetail.roleNames}">未分配角色</c:if>
            </span>
        </div>
        <div class="detail-item full"><span class="k">备注</span><span class="v">${userDetail.remark}</span></div>
    </div>
    <div class="form-actions">
        <button class="btn btn-cancel" onclick="window.location.href='${ctx}/system/users'">返回列表</button>
    </div>
</div>
</body>
</html>
