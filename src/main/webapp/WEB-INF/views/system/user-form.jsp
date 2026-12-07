<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty userDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑用户' : '新增用户'}</title>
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
        .tip { color: #dc2626; font-size: 12px; margin-top: 4px; display: none; }
    </style>
</head>
<body>
<div class="panel">
    <h2>${isEdit ? '编辑用户' : '新增用户'}</h2>
    <form id="userForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${userDetail.id}"></c:if>
        <div class="form-grid">
            <div class="form-group">
                <label>登录账号</label>
                <input type="text" id="username" value="${userDetail.username}" ${isEdit ? 'readonly' : ''}>
            </div>
            <div class="form-group">
                <label>${isEdit ? '登录密码（留空不修改）' : '登录密码'}</label>
                <input type="password" id="password">
            </div>
            <div class="form-group">
                <label>昵称</label>
                <input type="text" id="nickname" value="${userDetail.nickname}">
            </div>
            <div class="form-group">
                <label>真实姓名</label>
                <input type="text" id="realName" value="${userDetail.realName}">
            </div>
            <div class="form-group">
                <label>性别</label>
                <select id="gender">
                    <option value="0" ${userDetail.gender == 0 ? 'selected' : ''}>未知</option>
                    <option value="1" ${userDetail.gender == 1 ? 'selected' : ''}>男</option>
                    <option value="2" ${userDetail.gender == 2 ? 'selected' : ''}>女</option>
                </select>
            </div>
            <div class="form-group">
                <label>状态</label>
                <select id="status">
                    <option value="1" ${userDetail.status == 1 ? 'selected' : ''}>正常</option>
                    <option value="0" ${userDetail.status == 0 ? 'selected' : ''}>停用</option>
                </select>
            </div>
            <div class="form-group">
                <label>手机号</label>
                <input type="text" id="phone" value="${userDetail.phone}">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="text" id="email" value="${userDetail.email}">
            </div>
            <div class="form-group">
                <label>所属部门</label>
                <input type="text" id="department" value="${userDetail.department}">
            </div>
            <div class="form-group">
                <label>岗位</label>
                <input type="text" id="position" value="${userDetail.position}">
            </div>
            <div class="form-group full">
                <label>备注</label>
                <textarea id="remark" rows="3">${userDetail.remark}</textarea>
            </div>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    function collectPayload() {
        var payload = {
            username: document.getElementById('username').value.trim(),
            nickname: document.getElementById('nickname').value.trim(),
            realName: document.getElementById('realName').value.trim(),
            gender: parseInt(document.getElementById('gender').value, 10),
            status: parseInt(document.getElementById('status').value, 10),
            phone: document.getElementById('phone').value.trim(),
            email: document.getElementById('email').value.trim(),
            department: document.getElementById('department').value.trim(),
            position: document.getElementById('position').value.trim(),
            remark: document.getElementById('remark').value.trim()
        };
        var password = document.getElementById('password').value;
        if (password) {
            payload.password = password;
        }
        if (${isEdit ? 'true' : 'false'}) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        return payload;
    }

    function submitForm() {
        var edit = ${isEdit ? 'true' : 'false'};
        var url = '${ctx}/api/users';
        var method = edit ? 'PUT' : 'POST';
        var request = new XMLHttpRequest();
        request.open(method, url, true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState !== 4) {
                return;
            }
            var result = null;
            try {
                result = JSON.parse(request.responseText);
            } catch (e) {
                alert('保存失败：服务器返回异常（HTTP ' + request.status + '）');
                return;
            }
            if (request.status === 200 && result.code === 200) {
                goBack();
            } else {
                alert(result.message || ('保存失败（HTTP ' + request.status + '）'));
            }
        };
        request.send(JSON.stringify(collectPayload()));
    }

    function goBack() {
        window.location.href = '${ctx}/system/users';
    }
</script>
</body>
</html>
