<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty customerDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑客户' : '新增客户'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 820px;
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
    <h2>${isEdit ? '编辑客户' : '新增客户'}</h2>
    <form id="customerForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${customerDetail.id}"></c:if>
        <div class="form-grid">
            <div class="form-group">
                <label>客户名称</label>
                <input type="text" id="customerName" value="${customerDetail.customerName}">
            </div>
            <div class="form-group">
                <label>客户编码</label>
                <input type="text" id="customerCode" value="${customerDetail.customerCode}" ${isEdit ? 'readonly' : ''}>
            </div>
            <div class="form-group">
                <label>公司名称</label>
                <input type="text" id="companyName" value="${customerDetail.companyName}">
            </div>
            <div class="form-group">
                <label>统一社会信用代码</label>
                <input type="text" id="creditCode" value="${customerDetail.creditCode}">
            </div>
            <div class="form-group">
                <label>联系人</label>
                <input type="text" id="contactPerson" value="${customerDetail.contactPerson}">
            </div>
            <div class="form-group">
                <label>联系手机</label>
                <input type="text" id="phone" value="${customerDetail.phone}">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="text" id="email" value="${customerDetail.email}">
            </div>
            <div class="form-group">
                <label>所属行业</label>
                <input type="text" id="industry" value="${customerDetail.industry}">
            </div>
            <div class="form-group">
                <label>客户等级</label>
                <select id="level">
                    <option value="1" ${customerDetail.level == 1 ? 'selected' : ''}>潜在客户</option>
                    <option value="2" ${customerDetail.level == 2 ? 'selected' : ''}>意向客户</option>
                    <option value="3" ${customerDetail.level == 3 ? 'selected' : ''}>成交客户</option>
                    <option value="4" ${customerDetail.level == 4 ? 'selected' : ''}>流失客户</option>
                </select>
            </div>
            <div class="form-group">
                <label>客户来源</label>
                <select id="source">
                    <option value="1" ${customerDetail.source == 1 ? 'selected' : ''}>线上推广</option>
                    <option value="2" ${customerDetail.source == 2 ? 'selected' : ''}>电话开发</option>
                    <option value="3" ${customerDetail.source == 3 ? 'selected' : ''}>展会获客</option>
                    <option value="4" ${customerDetail.source == 4 ? 'selected' : ''}>老客户转介绍</option>
                </select>
            </div>
            <div class="form-group">
                <label>所在地区</label>
                <input type="text" id="region" value="${customerDetail.region}">
            </div>
            <div class="form-group">
                <label>公司网站</label>
                <input type="text" id="website" value="${customerDetail.website}">
            </div>
            <div class="form-group full">
                <label>详细地址</label>
                <input type="text" id="address" value="${customerDetail.address}">
            </div>
            <div class="form-group full">
                <label>备注</label>
                <textarea id="remark" rows="3">${customerDetail.remark}</textarea>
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
        var edit = ${isEdit ? 'true' : 'false'};
        var payload = {
            customerName: document.getElementById('customerName').value.trim(),
            customerCode: document.getElementById('customerCode').value.trim(),
            companyName: document.getElementById('companyName').value.trim(),
            creditCode: document.getElementById('creditCode').value.trim(),
            contactPerson: document.getElementById('contactPerson').value.trim(),
            phone: document.getElementById('phone').value.trim(),
            email: document.getElementById('email').value.trim(),
            industry: document.getElementById('industry').value.trim(),
            level: parseInt(document.getElementById('level').value, 10),
            source: parseInt(document.getElementById('source').value, 10),
            region: document.getElementById('region').value.trim(),
            website: document.getElementById('website').value.trim(),
            address: document.getElementById('address').value.trim(),
            remark: document.getElementById('remark').value.trim()
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/customers', true);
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
        window.location.href = '${ctx}/customer/customers';
    }
</script>
</body>
</html>
