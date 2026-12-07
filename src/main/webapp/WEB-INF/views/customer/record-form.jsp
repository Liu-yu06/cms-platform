<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增跟进记录</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 720px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 20px; }
        .form-group { display: flex; flex-direction: column; }
        .form-group.full { grid-column: 1 / 3; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group select, .form-group textarea {
            padding: 9px 11px; border: 1px solid #d4dae3; border-radius: 6px; font-size: 13px; }
        .form-actions { margin-top: 24px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>新增跟进记录</h2>
    <form id="recordForm">
        <div class="form-grid">
            <div class="form-group">
                <label>关联客户ID</label>
                <input type="number" id="customerId" value="${param.customerId}">
            </div>
            <div class="form-group">
                <label>跟进方式</label>
                <select id="contactType">
                    <option value="1">电话沟通</option>
                    <option value="2">上门拜访</option>
                    <option value="3">微信/在线</option>
                    <option value="4">邮件往来</option>
                </select>
            </div>
            <div class="form-group">
                <label>联系人</label>
                <input type="text" id="contactPerson">
            </div>
            <div class="form-group">
                <label>联系电话</label>
                <input type="text" id="contactPhone">
            </div>
            <div class="form-group">
                <label>跟进结果</label>
                <select id="resultStatus">
                    <option value="1">良好，继续跟进</option>
                    <option value="2">一般，保持观察</option>
                    <option value="3">不佳，暂缓跟进</option>
                </select>
            </div>
            <div class="form-group">
                <label>跟进时间</label>
                <input type="datetime-local" id="contactTime">
            </div>
            <div class="form-group full">
                <label>跟进主题</label>
                <input type="text" id="title">
            </div>
            <div class="form-group full">
                <label>跟进内容</label>
                <textarea id="content" rows="4"></textarea>
            </div>
            <div class="form-group full">
                <label>下一步计划</label>
                <textarea id="nextPlan" rows="2"></textarea>
            </div>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    function submitForm() {
        var payload = {
            customerId: parseInt(document.getElementById('customerId').value, 10),
            contactType: parseInt(document.getElementById('contactType').value, 10),
            contactPerson: document.getElementById('contactPerson').value.trim(),
            contactPhone: document.getElementById('contactPhone').value.trim(),
            resultStatus: parseInt(document.getElementById('resultStatus').value, 10),
            title: document.getElementById('title').value.trim(),
            content: document.getElementById('content').value.trim(),
            nextPlan: document.getElementById('nextPlan').value.trim()
        };
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/contact-records', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                if (result.code === 200) {
                    goBack();
                } else {
                    alert(result.message || '保存失败');
                }
            }
        };
        request.send(JSON.stringify(payload));
    }

    function goBack() {
        window.location.href = '${ctx}/customer/records';
    }
</script>
</body>
</html>
