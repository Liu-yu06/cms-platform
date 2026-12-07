/* 登录页交互逻辑 */
(function () {
    'use strict';

    var form = document.getElementById('login-form');
    var tip = document.getElementById('login-tip');
    var captchaImage = document.getElementById('captcha-image');

    /**
     * 刷新验证码：后端返回图片字节与 session 答案。
     */
    function refreshCaptcha() {
        captchaImage.src = '../api/auth/captcha?ts=' + Date.now();
    }

    captchaImage.onclick = refreshCaptcha;
    refreshCaptcha();

    /**
     * 读取 URL 中的回跳地址。
     */
    function getRedirectUrl() {
        var match = new RegExp('[?&]redirect=([^&]*)').exec(window.location.search);
        if (!match) {
            return null;
        }
        return decodeURIComponent(match[1]);
    }

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        tip.textContent = '';

        var username = document.getElementById('username').value.trim();
        var password = document.getElementById('password').value;
        var captcha = document.getElementById('captcha').value.trim();

        if (!username) {
            tip.textContent = '请输入登录账号';
            return;
        }
        if (!password) {
            tip.textContent = '请输入登录密码';
            return;
        }
        if (!captcha) {
            tip.textContent = '请输入验证码计算结果';
            return;
        }

        var payload = {
            username: username,
            password: password,
            captchaCode: captcha
        };

        CmsRequest.post('/api/auth/login', payload).then(function (result) {
            CmsCommon.toast('登录成功，正在进入系统', 'success');
            var redirect = getRedirectUrl();
            setTimeout(function () {
                window.location.href = redirect || 'main.html';
            }, 500);
        }).catch(function (error) {
            tip.textContent = error.message || '登录失败';
            refreshCaptcha();
        });
    });
})();
