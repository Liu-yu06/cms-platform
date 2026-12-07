<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>客户详情</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 860px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); margin-bottom: 16px; }
        .panel h2 { margin: 0 0 20px; font-size: 17px; }
        .detail-grid { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 14px 20px; }
        .detail-item { display: flex; flex-direction: column; }
        .detail-item.span2 { grid-column: span 2; }
        .detail-item.full { grid-column: 1 / 4; }
        .detail-item .k { font-size: 12px; color: #8a94a6; margin-bottom: 4px; }
        .detail-item .v { font-size: 14px; color: #2d3748; padding-bottom: 9px;
                          border-bottom: 1px solid #f0f3f7; }
        .record-line { padding: 12px 0; border-bottom: 1px solid #f0f3f7; }
        .record-line:last-child { border-bottom: none; }
        .record-head { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 13px; }
        .record-content { font-size: 13px; color: #4a5568; }
        .badge { display: inline-block; padding: 2px 9px; border-radius: 10px; font-size: 12px; }
        .level-badge { background: #eef3ff; color: #3563e9; }
        .form-actions { margin-top: 6px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>客户详情</h2>
    <div class="detail-grid">
        <div class="detail-item"><span class="k">客户名称</span><span class="v">${customerDetail.customerName}</span></div>
        <div class="detail-item"><span class="k">客户编码</span><span class="v">${customerDetail.customerCode}</span></div>
        <div class="detail-item"><span class="k">等级</span><span class="v"><span class="badge level-badge">${customerDetail.levelName}</span></span></div>
        <div class="detail-item span2"><span class="k">公司名称</span><span class="v">${customerDetail.companyName}</span></div>
        <div class="detail-item"><span class="k">来源</span><span class="v">${customerDetail.sourceName}</span></div>
        <div class="detail-item"><span class="k">联系人</span><span class="v">${customerDetail.contactPerson}</span></div>
        <div class="detail-item"><span class="k">手机</span><span class="v">${customerDetail.phone}</span></div>
        <div class="detail-item"><span class="k">邮箱</span><span class="v">${customerDetail.email}</span></div>
        <div class="detail-item"><span class="k">所属行业</span><span class="v">${customerDetail.industry}</span></div>
        <div class="detail-item"><span class="k">地区</span><span class="v">${customerDetail.region}</span></div>
        <div class="detail-item full"><span class="k">详细地址</span><span class="v">${customerDetail.address}</span></div>
        <div class="detail-item"><span class="k">负责人</span><span class="v">${customerDetail.ownerName}</span></div>
        <div class="detail-item"><span class="k">成交金额</span><span class="v">${customerDetail.dealAmount}</span></div>
        <div class="detail-item"><span class="k">下次联系时间</span>
            <span class="v"><fmt:formatDate value="${customerDetail.nextContactTime}" pattern="yyyy-MM-dd"/></span>
        </div>
        <div class="detail-item full"><span class="k">备注</span><span class="v">${customerDetail.remark}</span></div>
    </div>
</div>

<div class="panel">
    <h2>最近跟进记录（共 ${customerDetail.contactRecordCount} 条）</h2>
    <c:forEach items="${customerDetail.recentRecords}" var="record">
        <div class="record-line">
            <div class="record-head">
                <span><strong>${record.title}</strong> · ${record.contactTypeName}</span>
                <span>${record.contactUserName} / <fmt:formatDate value="${record.contactTime}" pattern="yyyy-MM-dd HH:mm"/></span>
            </div>
            <div class="record-content">${record.content}</div>
        </div>
    </c:forEach>
    <c:if test="${empty customerDetail.recentRecords}">
        <p style="color:#98a2b0;">暂无跟进记录</p>
    </c:if>
    <div class="form-actions">
        <button class="btn btn-cancel" onclick="window.location.href='${ctx}/customer/customers'">返回列表</button>
    </div>
</div>
</body>
</html>
