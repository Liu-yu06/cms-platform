<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>分类管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .tree-parent { border: 1px solid #e6ebf2; border-radius: 8px; margin-bottom: 14px; overflow: hidden; }
        .parent-head { background: #eef3ff; padding: 12px 16px; display: flex; justify-content: space-between; align-items: center; }
        .parent-name { font-weight: 600; color: #3563e9; }
        .count-pill { background: #fff; border: 1px solid #d8e0ea; border-radius: 11px; padding: 2px 11px; font-size: 12px; color: #5a6573; text-decoration: none; }
        .count-pill:hover { color: #3563e9; border-color: #3563e9; }
        .name-link { color: inherit; text-decoration: none; font-weight: 600; }
        .name-link:hover { color: #3563e9; text-decoration: underline; }
        .child-row { display: flex; justify-content: space-between; padding: 10px 16px 10px 30px; border-top: 1px solid #f0f3f7; font-size: 13px; }
        .child-name { color: #374151; }
        .meta { color: #8a94a6; font-size: 12px; }
        .empty-tip { color: #98a2b0; padding: 24px; text-align: center; }
        .op-link { color: #3563e9; text-decoration: none; margin-left: 10px; font-size: 12px; }
        .op-link:hover { text-decoration: underline; }
        .op-danger { color: #dc2626; }
        .op-area { white-space: nowrap; }
    </style>
</head>
<body>
<div class="panel">
    <div style="display:flex;justify-content:space-between;align-items:center;margin:0 0 18px;">
        <h2 style="margin:0;font-size:17px;color:#2d3748;">分类管理</h2>
        <cms:auth permission="content:category:add"><a class="op-link" style="background:#3563e9;color:#fff;padding:8px 16px;border-radius:5px;margin-left:0;"
           href="${ctx}/content/categories/new">+ 新增一级分类</a></cms:auth>
    </div>

    <c:forEach items="${categoryTree}" var="parent">
        <div class="tree-parent">
            <div class="parent-head">
                <span class="parent-name"><a class="name-link" href="${ctx}/content/categories/${parent.id}/articles"
                                              title="查看该分类下的文章"><c:out value="${parent.categoryName}"/></a>
                    <span class="meta">（<c:out value="${parent.categoryCode}"/>）</span>
                </span>
                <span class="op-area">
                    <a class="count-pill" href="${ctx}/content/categories/${parent.id}/articles" title="查看该分类下的文章">文章 ${parent.articleCount} 篇</a>
                    <a class="op-link" href="${ctx}/content/categories/${parent.id}/articles">查看文章</a>
                    <cms:auth permission="content:category:add"><a class="op-link" style="color:#14b8a6;"
                       href="${ctx}/content/categories/new?parentId=${parent.id}">+ 新增子分类</a></cms:auth>
                    <cms:auth permission="content:category:edit"><a class="op-link" href="${ctx}/content/categories/${parent.id}/edit">编辑</a></cms:auth>
                    <cms:auth permission="content:category:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteCategory(${parent.id})">删除</a></cms:auth>
                </span>
            </div>
            <c:forEach items="${parent.children}" var="child">
                <div class="child-row">
                    <span class="child-name"><a class="name-link" href="${ctx}/content/categories/${child.id}/articles"
                                                title="查看该分类下的文章"><c:out value="${child.categoryName}"/></a>
                        <span class="meta">/ <c:out value="${child.categoryCode}"/></span>
                    </span>
                    <span class="op-area">
                        <a class="meta op-link" style="margin-left:0;" href="${ctx}/content/categories/${child.id}/articles">排序 ${child.sortNo}，文章 ${child.articleCount} 篇</a>
                        <a class="op-link" href="${ctx}/content/categories/${child.id}/articles">查看文章</a>
                        <cms:auth permission="content:category:delete"><a class="op-link op-danger" href="javascript:void(0);"
                           onclick="deleteCategory(${child.id})">删除</a></cms:auth>
                    </span>
                </div>
            </c:forEach>
            <c:if test="${empty parent.children}">
                <div class="child-row">
                    <span class="meta">暂无子分类</span>
                    <cms:auth permission="content:category:add"><a class="op-link" style="color:#14b8a6;"
                       href="${ctx}/content/categories/new?parentId=${parent.id}">+ 新增子分类</a></cms:auth>
                </div>
            </c:if>
        </div>
    </c:forEach>

    <c:if test="${empty categoryTree}">
        <div class="empty-tip">暂无分类数据</div>
    </c:if>
</div>
<script>
    /**
     * 删除分类：存在子分类或关联文章时后端会拒绝，前端先做确认。
     */
    function deleteCategory(id) {
        if (!confirm('确定要删除该分类吗？若存在子分类或关联文章将无法删除。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/categories/' + id, true);
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        window.location.reload();
                    } else {
                        alert(result.message || '删除失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send();
    }
</script>
</body>
</html>
