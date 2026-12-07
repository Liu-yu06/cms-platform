<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>CMS 企业内容管理平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        * { box-sizing: border-box; }
        html, body { margin: 0; height: 100%; font-family: "Microsoft YaHei", Arial, sans-serif; }
        .layout { display: flex; height: 100vh; }
        .sidebar {
            width: 220px;
            background: linear-gradient(180deg, #1e293b 0%, #162033 100%);
            color: #c7d2e0;
            flex-shrink: 0;
            overflow-y: auto;
        }
        .sidebar::-webkit-scrollbar { width: 6px; }
        .sidebar::-webkit-scrollbar-thumb { background: rgba(255,255,255,.14); border-radius: 3px; }
        .brand {
            display: flex; align-items: center; gap: 10px;
            padding: 16px 18px;
            font-size: 16px;
            font-weight: bold;
            color: #fff;
            border-bottom: 1px solid rgba(255,255,255,.08);
        }
        .brand .logo-mark {
            width: 30px; height: 30px; border-radius: 8px;
            display: flex; align-items: center; justify-content: center;
            font-size: 14px; font-weight: 700;
            background: linear-gradient(135deg, #3563e9, #14b8a6);
            color: #fff;
        }
        .menu-group { padding: 8px 0; border-bottom: 1px solid rgba(255,255,255,.06); }
        .menu-title {
            padding: 10px 18px 6px;
            font-size: 12px;
            color: #8da0b8;
            letter-spacing: 1px;
        }
        .menu-item {
            display: block;
            padding: 10px 18px 10px 32px;
            color: #c7d2e0;
            text-decoration: none;
            font-size: 13px;
            cursor: pointer;
            border-left: 3px solid transparent;
            transition: background .15s, color .15s;
        }
        .menu-item:hover { background: rgba(255,255,255,.06); color: #fff; }
        .menu-item.active { background: rgba(53,99,233,.22); border-left-color: #3563e9; color: #fff; }
        .main-area { flex: 1; display: flex; flex-direction: column; min-width: 0; }
        .topbar {
            height: 56px;
            background: #fff;
            border-bottom: 1px solid #eef0f4;
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 22px;
        }
        .topbar .page-title { font-size: 15px; color: #1f2937; font-weight: 600; }
        .topbar .user-info { font-size: 13px; color: #6b7280; display: flex; align-items: center; gap: 16px; }
        .topbar .user-info .avatar {
            width: 32px; height: 32px; border-radius: 50%;
            display: flex; align-items: center; justify-content: center;
            background: #eef3ff; color: #3563e9; font-size: 13px; font-weight: 600;
        }
        .btn-logout {
            padding: 7px 15px;
            background: #fff;
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            cursor: pointer;
            font-size: 13px;
            color: #374151;
            transition: border-color .15s, color .15s, background .15s;
        }
        .btn-logout:hover { border-color: #dc2626; color: #dc2626; background: #fef2f2; }
        .content-frame { flex: 1; border: none; width: 100%; background: #f5f7fb; }
    </style>
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <div class="brand">
            <span class="logo-mark">C</span>
            <span>CMS 管理平台</span>
        </div>

        <%-- 菜单按当前用户权限渲染：分组内任一菜单有权限才显示该分组 --%>
        <div class="menu-group">
            <cms:auth permission="monitor:dashboard:list">
            <a class="menu-item" href="${ctx}/dashboard" target="contentFrame">仪表盘</a>
            </cms:auth>
            <a class="menu-item" href="${ctx}/profile" target="contentFrame">个人中心</a>
        </div>

        <cms:auth permission="system:user:list,system:role:list,system:permission:list">
        <div class="menu-group">
            <div class="menu-title">系统管理</div>
            <cms:auth permission="system:user:list">
            <a class="menu-item" href="${ctx}/system/users" target="contentFrame">用户管理</a>
            </cms:auth>
            <cms:auth permission="system:role:list">
            <a class="menu-item" href="${ctx}/system/roles" target="contentFrame">角色管理</a>
            </cms:auth>
            <cms:auth permission="system:permission:list">
            <a class="menu-item" href="${ctx}/system/permissions" target="contentFrame">权限管理</a>
            </cms:auth>
        </div>
        </cms:auth>

        <cms:auth permission="content:article:list,content:category:list,content:tag:list,content:comment:list,content:attachment:list">
        <div class="menu-group">
            <div class="menu-title">内容管理</div>
            <cms:auth permission="content:article:list">
            <a class="menu-item" href="${ctx}/content/articles" target="contentFrame">文章管理</a>
            </cms:auth>
            <cms:auth permission="content:category:list">
            <a class="menu-item" href="${ctx}/content/categories" target="contentFrame">分类管理</a>
            </cms:auth>
            <cms:auth permission="content:tag:list">
            <a class="menu-item" href="${ctx}/content/tags" target="contentFrame">标签管理</a>
            </cms:auth>
            <cms:auth permission="content:comment:list">
            <a class="menu-item" href="${ctx}/content/comments" target="contentFrame">评论管理</a>
            </cms:auth>
            <cms:auth permission="content:attachment:list">
            <a class="menu-item" href="${ctx}/content/attachments" target="contentFrame">附件管理</a>
            </cms:auth>
        </div>
        </cms:auth>

        <cms:auth permission="customer:customer:list,customer:record:list">
        <div class="menu-group">
            <div class="menu-title">客户关系</div>
            <cms:auth permission="customer:customer:list">
            <a class="menu-item" href="${ctx}/customer/customers" target="contentFrame">客户管理</a>
            </cms:auth>
            <cms:auth permission="customer:record:list">
            <a class="menu-item" href="${ctx}/customer/records" target="contentFrame">跟进记录</a>
            </cms:auth>
        </div>
        </cms:auth>

        <cms:auth permission="monitor:operlog:list,monitor:loginlog:list">
        <div class="menu-group">
            <div class="menu-title">运维监控</div>
            <cms:auth permission="monitor:operlog:list">
            <a class="menu-item" href="${ctx}/monitor/operation-logs" target="contentFrame">操作日志</a>
            </cms:auth>
            <cms:auth permission="monitor:loginlog:list">
            <a class="menu-item" href="${ctx}/monitor/login-logs" target="contentFrame">登录日志</a>
            </cms:auth>
        </div>
        </cms:auth>
    </aside>

    <div class="main-area">
        <div class="topbar">
            <span class="page-title">欢迎使用企业内容与客户关系管理系统</span>
            <div class="user-info">
                <span class="avatar"><c:out value="${currentUser.nickname != null ? currentUser.nickname.substring(0,1) : currentUser.username.substring(0,1)}"/></span>
                <span><c:out value="${currentUser.nickname != null ? currentUser.nickname : currentUser.username}"/></span>
                <button class="btn-logout" onclick="logout()">退出登录</button>
            </div>
        </div>
        <iframe name="contentFrame" class="content-frame" src="${ctx}${defaultPage}"></iframe>
    </div>
</div>
<script>
    function logout() {
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/auth/logout', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            window.location.href = '${ctx}/login';
        };
        request.send('{}');
    }

    document.querySelectorAll('.menu-item').forEach(function (item) {
        item.addEventListener('click', function () {
            document.querySelectorAll('.menu-item').forEach(function (i) {
                i.classList.remove('active');
            });
            item.classList.add('active');
        });
    });
</script>
</body>
</html>
