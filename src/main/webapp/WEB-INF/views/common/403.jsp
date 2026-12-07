<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>403 无权限</title>
    <style>
        body { margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center;
               font-family: "Microsoft YaHei", Arial; background: #f4f6f9; }
        .box { text-align: center; }
        .code { font-size: 80px; font-weight: 700; color: #dc2626; margin: 0; }
        .msg { color: #5a6573; margin: 10px 0 24px; }
        a { display: inline-block; padding: 9px 22px; background: #3563e9; color: #fff;
            text-decoration: none; border-radius: 6px; }
    </style>
</head>
<body>
<div class="box">
    <p class="code">403</p>
    <p class="msg">抱歉，您没有访问该资源的权限</p>
    <a href="${ctx}/home" target="_top">返回首页</a>
</div>
</body>
</html>
