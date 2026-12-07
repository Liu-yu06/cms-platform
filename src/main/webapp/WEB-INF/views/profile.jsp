<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>个人中心</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 680px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 20px; }
        .form-group { display: flex; flex-direction: column; }
        .form-group.full { grid-column: 1 / 3; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group select { padding: 9px 11px; border: 1px solid #d4dae3;
                                                 border-radius: 6px; font-size: 13px; }
        .form-actions { margin-top: 24px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .avatar-box { display: flex; align-items: center; gap: 14px; margin-bottom: 20px; }
        .avatar-circle { width: 64px; height: 64px; border-radius: 50%; background: #3563e9;
                         color: #fff; display: flex; align-items: center; justify-content: center;
                         font-size: 26px; }
    </style>
</head>
<body>
<div class="panel">
    <h2>个人中心</h2>
    <div class="avatar-box">
        <div class="avatar-circle" id="avatarCircle">U</div>
        <div>
            <div style="font-size:16px;font-weight:600;" id="headName">用户</div>
            <div style="font-size:12px;color:#8a94a6;" id="headDept">部门</div>
        </div>
    </div>
    <form id="profileForm">
        <div class="form-grid">
            <div class="form-group">
                <label>登录账号（不可修改）</label>
                <input type="text" id="username" readonly>
            </div>
            <div class="form-group">
                <label>昵称</label>
                <input type="text" id="nickname">
            </div>
            <div class="form-group">
                <label>真实姓名</label>
                <input type="text" id="realName">
            </div>
            <div class="form-group">
                <label>性别</label>
                <select id="gender">
                    <option value="0">未知</option>
                    <option value="1">男</option>
                    <option value="2">女</option>
                </select>
            </div>
            <div class="form-group">
                <label>手机号</label>
                <input type="text" id="phone">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="text" id="email">
            </div>
            <div class="form-group">
                <label>部门</label>
                <input type="text" id="department" readonly>
            </div>
            <div class="form-group">
                <label>岗位</label>
                <input type="text" id="position" readonly>
            </div>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="saveProfile()">保存修改</button>
        </div>
    </form>
</div>
<script>
    function loadProfile() {
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/users/profile', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                if (result.code === 200) {
                    fillForm(result.data);
                }
            }
        };
        request.send();
    }

    function fillForm(data) {
        document.getElementById('username').value = data.username;
        document.getElementById('nickname').value = data.nickname;
        document.getElementById('realName').value = data.realName;
        document.getElementById('gender').value = data.gender;
        document.getElementById('phone').value = data.phone;
        document.getElementById('email').value = data.email;
        document.getElementById('department').value = data.department;
        document.getElementById('position').value = data.position;
        document.getElementById('headName').textContent = data.nickname || data.username;
        document.getElementById('headDept').textContent = data.department || '';
        document.getElementById('avatarCircle').textContent =
            (data.nickname || data.username).charAt(0).toUpperCase();
    }

    function saveProfile() {
        var payload = {
            id: null,
            nickname: document.getElementById('nickname').value.trim(),
            realName: document.getElementById('realName').value.trim(),
            gender: parseInt(document.getElementById('gender').value, 10),
            phone: document.getElementById('phone').value.trim(),
            email: document.getElementById('email').value.trim()
        };
        var request = new XMLHttpRequest();
        request.open('PUT', '${ctx}/api/users/profile', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                alert(result.code === 200 ? '保存成功' : (result.message || '保存失败'));
            }
        };
        request.send(JSON.stringify(payload));
    }

    loadProfile();
</script>
</body>
</html>
