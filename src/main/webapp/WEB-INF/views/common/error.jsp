<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>系统异常</title>
    <style>
        body { margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center;
               font-family: "Microsoft YaHei", Arial; background: #f4f6f9; }
        .box { text-align: center; max-width: 520px; }
        .code { font-size: 80px; font-weight: 700; color: #d97706; margin: 0; }
        .msg { color: #5a6573; margin: 10px 0 24px; }
        a { display: inline-block; padding: 9px 22px; background: #3563e9; color: #fff;
            text-decoration: none; border-radius: 6px; }
    </style>
</head>
<body>
<div class="box">
    <p class="code">500</p>
    <p class="msg">系统繁忙，请稍后再试；若问题持续存在请联系管理员</p>
    <a href="${ctx}/home">返回首页</a>
</div>
</body>
</html>
