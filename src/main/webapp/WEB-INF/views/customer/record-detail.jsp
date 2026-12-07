<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>跟进记录详情</title>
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
        .type-badge { display: inline-block; background: #eef3ff; color: #3563e9;
                      border-radius: 10px; padding: 2px 10px; font-size: 12px; }
        .form-actions { margin-top: 22px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>跟进记录详情</h2>
    <div class="detail-grid">
        <div class="detail-item"><span class="k">跟进主题</span><span class="v">${recordDetail.title}</span></div>
        <div class="detail-item"><span class="k">跟进方式</span>
            <span class="v"><span class="type-badge">${recordDetail.contactTypeName}</span></span>
        </div>
        <div class="detail-item"><span class="k">客户名称</span><span class="v">${recordDetail.customerName}</span></div>
        <div class="detail-item"><span class="k">跟进结果</span><span class="v">${recordDetail.resultStatusName}</span></div>
        <div class="detail-item"><span class="k">联系人</span><span class="v">${recordDetail.contactPerson}</span></div>
        <div class="detail-item"><span class="k">联系电话</span><span class="v">${recordDetail.contactPhone}</span></div>
        <div class="detail-item"><span class="k">跟进人</span><span class="v">${recordDetail.contactUserName}</span></div>
        <div class="detail-item"><span class="k">跟进时间</span>
            <span class="v"><fmt:formatDate value="${recordDetail.contactTime}" pattern="yyyy-MM-dd HH:mm"/></span>
        </div>
        <div class="detail-item full"><span class="k">跟进内容</span><span class="v">${recordDetail.content}</span></div>
        <div class="detail-item full"><span class="k">下一步计划</span><span class="v">${recordDetail.nextPlan}</span></div>
        <div class="detail-item"><span class="k">下次联系时间</span>
            <span class="v"><fmt:formatDate value="${recordDetail.nextContactTime}" pattern="yyyy-MM-dd"/></span>
        </div>
        <div class="detail-item"><span class="k">地点</span><span class="v">${recordDetail.location}</span></div>
    </div>
    <div class="form-actions">
        <button class="btn btn-cancel" onclick="window.location.href='${ctx}/customer/records'">返回列表</button>
    </div>
</div>
</body>
</html>
