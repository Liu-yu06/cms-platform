<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - CMS 企业内容管理平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body {
            margin: 0;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #243b8f 0%, #3563e9 55%, #14b8a6 100%);
        }
        .login-card {
            width: 380px;
            padding: 40px 36px;
            background: rgba(255, 255, 255, 0.97);
            border-radius: 14px;
            box-shadow: 0 16px 48px rgba(15, 23, 42, 0.32);
        }
        .login-card .brand-row {
            display: flex; flex-direction: column; align-items: center; gap: 8px;
            margin-bottom: 26px;
        }
        .login-card .brand-row .logo-mark {
            width: 46px; height: 46px; border-radius: 12px;
            display: flex; align-items: center; justify-content: center;
            font-size: 20px; font-weight: 700; color: #fff;
            background: linear-gradient(135deg, #3563e9, #14b8a6);
            box-shadow: 0 4px 12px rgba(53, 99, 233, .35);
        }
        .login-card h1 {
            margin: 0;
            font-size: 21px;
            color: #1f2937;
            text-align: center;
        }
        .login-card .subtitle {
            margin: 0;
            font-size: 12px;
            color: #9ca3af;
            text-align: center;
        }
        .form-group {
            margin-bottom: 16px;
        }
        .form-group label {
            display: block;
            margin-bottom: 6px;
            font-size: 13px;
            color: #4b5563;
        }
        .form-group input {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            font-size: 14px;
            box-sizing: border-box;
            transition: border-color .15s, box-shadow .15s;
        }
        .form-group input:focus {
            outline: none;
            border-color: #3563e9;
            box-shadow: 0 0 0 3px rgba(53, 99, 233, .14);
        }
        .btn-login {
            width: 100%;
            margin-top: 8px;
            padding: 11px;
            background: #3563e9;
            color: #fff;
            border: none;
            border-radius: 8px;
            font-size: 15px;
            cursor: pointer;
            box-shadow: 0 4px 12px rgba(53, 99, 233, .32);
            transition: background .15s, box-shadow .15s;
        }
        .btn-login:hover {
            background: #2b56d8;
            box-shadow: 0 6px 16px rgba(53, 99, 233, .38);
        }
        .login-tip {
            margin: 18px 0 0;
            padding: 11px 13px;
            background: #f5f7fb;
            border-radius: 8px;
            font-size: 12px;
            color: #6b7280;
            line-height: 1.8;
        }
        .error-text {
            margin: 0 0 14px;
            padding: 9px 12px;
            background: #fef2f2;
            border-radius: 8px;
            color: #dc2626;
            font-size: 13px;
            display: none;
        }
    </style>
</head>
<body>
<div class="login-card">
    <div class="brand-row">
        <span class="logo-mark">C</span>
        <h1>CMS 企业内容管理平台</h1>
        <p class="subtitle">Spring + SpringMVC + MyBatis-Plus</p>
    </div>
    <p id="errorBox" class="error-text"></p>
    <form id="loginForm" onsubmit="return false;">
        <div class="form-group">
            <label for="username">登录账号</label>
            <input type="text" id="username" name="username" placeholder="请输入账号" autocomplete="username">
        </div>
        <div class="form-group">
            <label for="password">登录密码</label>
            <input type="password" id="password" name="password" placeholder="请输入密码" autocomplete="current-password">
        </div>
        <div class="form-group">
            <label for="captcha">验证码</label>
            <div style="display:flex;gap:10px;align-items:center;">
                <input type="text" id="captcha" name="captcha" placeholder="请计算算式结果"
                       autocomplete="off" style="flex:1;">
                <span id="captchaExpr" onclick="loadCaptcha()"
                      style="min-width:96px;text-align:center;cursor:pointer;padding:8px 10px;
                             background:#eef2f7;border-radius:6px;font-size:13px;color:#3563e9;"
                      title="点击刷新">加载中…</span>
            </div>
        </div>
        <button type="submit" class="btn-login" onclick="doLogin()">登 录</button>
    </form>
    <div class="login-tip">
        默认账号：admin / admin123<br>
        其余：editor、auditor、operator、normal，初始口令见部署说明
    </div>
</div>
<script>
    function showError(message) {
        var box = document.getElementById('errorBox');
        box.textContent = message;
        box.style.display = 'block';
    }

    /**
     * 拉取算术验证码，题目由服务端生成并绑定当前会话。
     */
    function loadCaptcha() {
        var expr = document.getElementById('captchaExpr');
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/auth/captcha', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                if (result.code === 200 && result.data) {
                    expr.textContent = result.data.captcha;
                } else {
                    expr.textContent = '刷新失败';
                }
            }
        };
        request.send();
    }

    var submitting = false;

    function doLogin() {
        if (submitting) {
            return;
        }
        var username = document.getElementById('username').value.trim();
        var password = document.getElementById('password').value;
        var captcha = document.getElementById('captcha').value.trim();
        if (!username || !password) {
            showError('请输入账号和密码');
            return;
        }
        if (!captcha) {
            showError('请先填写验证码计算结果');
            return;
        }
        // 提交锁：防止按 Enter 时 submit 按钮 click 与全局 keydown 监听重复触发，
        // 也避免用户快速双击登录按钮产生重复请求。
        submitting = true;
        var payload = JSON.stringify({username: username, password: password, captcha: captcha});
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/auth/login', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState !== 4) {
                return;
            }
            if (request.status === 200) {
                var result = JSON.parse(request.responseText);
                if (result.code === 200) {
                    var target = '${param.redirect}';
                    window.location.href = target ? decodeURIComponent(target) : '${ctx}/home';
                } else {
                    showError(result.message || '登录失败');
                    // 验证码一次性，失败后必须重新获取
                    document.getElementById('captcha').value = '';
                    submitting = false;
                    loadCaptcha();
                }
            } else {
                showError('网络或服务异常，状态码：' + request.status);
                submitting = false;
            }
        };
        request.send(payload);
    }

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Enter') {
            doLogin();
        }
    });

    // 页面加载即取一张验证码
    loadCaptcha();
</script>
</body>
</html>
