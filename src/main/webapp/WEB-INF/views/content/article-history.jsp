<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>文章历史版本</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 6px; font-size: 17px; color: #2d3748; }
        .sub-title { color: #6b7686; font-size: 13px; margin-bottom: 16px; }
        .tip { background: #eef3ff; color: #244bc4; border-radius: 6px; padding: 10px 14px; font-size: 13px; margin-bottom: 14px; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; text-decoration: none; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 11px 10px; text-align: left; border-bottom: 1px solid #eef1f5; vertical-align: top; }
        th { background: #f8fafc; color: #5a6573; font-weight: 600; }
        tr:hover td { background: #fafcfe; }
        .badge { display: inline-block; padding: 2px 8px; border-radius: 9px; font-size: 11px; }
        .badge-edit { background: #eef2f7; color: #4a5568; }
        .badge-rollback { background: #fffbeb; color: #d97706; }
        .badge-current { background: #ecfdf5; color: #16a34a; margin-left: 6px; }
        .op-link { color: #3563e9; text-decoration: none; margin-right: 9px; font-size: 13px; }
        .op-link:hover { text-decoration: underline; }
        .summary-cell { max-width: 360px; color: #5a6573; }
        .toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
        .preview-box { display: none; margin-top: 16px; border: 1px solid #d4dae3; border-radius: 6px; padding: 16px; }
        .preview-box h3 { margin: 0 0 10px; font-size: 15px; color: #2d3748; }
        .preview-content { font-size: 13px; line-height: 1.8; color: #374151; white-space: pre-wrap; max-height: 320px; overflow: auto; }
    </style>
</head>
<body>
<div class="panel">
    <div class="toolbar">
        <div>
            <h2>历史版本</h2>
            <div class="sub-title">文章：<c:out value="${articleTitle}"/></div>
        </div>
        <div>
            <cms:auth permission="content:article:edit"><a class="btn btn-primary" href="${ctx}/content/articles/${articleId}/edit">编辑文章</a></cms:auth>
            <a class="btn btn-cancel" href="${ctx}/content/articles">返回列表</a>
        </div>
    </div>

    <div class="tip">
        文章每次保存后自动生成一个版本。回滚到某一版本前，系统会先把当前内容存为一条新版本，因此回滚操作本身也可以再次回滚。
        仅草稿与已驳回状态的文章允许回滚；回滚只还原标题、分类、摘要、正文等内容字段，不影响浏览量、置顶等运营数据。
    </div>

    <table>
        <thead>
        <tr>
            <th>版本号</th>
            <th>标题</th>
            <th>分类</th>
            <th>摘要</th>
            <th>产生方式</th>
            <th>操作人</th>
            <th>存档时间</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${historyList}" var="history" varStatus="status">
            <tr>
                <td>V${history.versionNo}<c:if test="${status.first}"><span class="badge badge-current">当前</span></c:if></td>
                <td><c:out value="${history.title}"/></td>
                <td><c:out value="${history.categoryName}"/></td>
                <td class="summary-cell"><c:out value="${history.summary}"/></td>
                <td>
                    <span class="badge ${history.changeType == 'rollback' ? 'badge-rollback' : 'badge-edit'}">
                        <c:out value="${history.changeTypeName}"/>
                    </span>
                </td>
                <td><c:out value="${history.editorName}"/></td>
                <td><fmt:formatDate value="${history.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td>
                    <a class="op-link" href="javascript:void(0);" onclick="previewHistory(${history.id})">预览</a>
                    <c:if test="${not status.first}">
                        <a class="op-link" href="javascript:void(0);"
                           onclick="rollbackArticle(${history.id}, ${history.versionNo})">回滚到此版本</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty historyList}">
            <tr><td colspan="8" style="text-align:center;color:#98a2b0;padding:30px;">暂无历史版本，保存修改后将自动生成</td></tr>
        </c:if>
        </tbody>
    </table>

    <div class="preview-box" id="previewBox">
        <h3 id="previewTitle"></h3>
        <div class="preview-content" id="previewContent"></div>
    </div>
</div>
<script>
    var articleId = ${articleId};

    /**
     * 统一解析接口返回：非 200 状态码时读取后端 message。
     */
    function parseResponse(request) {
        try {
            return JSON.parse(request.responseText);
        } catch (e) {
            return { code: request.status, message: '服务返回了无法解析的数据' };
        }
    }

    /**
     * 预览历史版本的完整内容。
     */
    function previewHistory(historyId) {
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/articles/' + articleId + '/history/' + historyId, true);
        request.onreadystatechange = function () {
            if (request.readyState !== 4) {
                return;
            }
            var result = parseResponse(request);
            if (request.status === 200 && result.code === 200) {
                var box = document.getElementById('previewBox');
                document.getElementById('previewTitle').innerHTML =
                    'V' + result.data.versionNo + '　' + result.data.title;
                document.getElementById('previewContent').textContent = result.data.content || '（无正文）';
                box.style.display = 'block';
                box.scrollIntoView({ behavior: 'smooth' });
            } else {
                alert(result.message || '预览失败');
            }
        };
        request.send();
    }

    /**
     * 回滚到指定历史版本。
     */
    function rollbackArticle(historyId, versionNo) {
        if (!confirm('确定回滚到 V' + versionNo + ' 吗？当前内容会先自动存为一个新版本。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/articles/' + articleId + '/history/' + historyId + '/rollback', true);
        request.onreadystatechange = function () {
            if (request.readyState !== 4) {
                return;
            }
            var result = parseResponse(request);
            if (request.status === 200 && result.code === 200) {
                alert('回滚成功，回滚前的内容已保存为 V' + result.data);
                window.location.reload();
            } else {
                alert(result.message || '回滚失败');
            }
        };
        request.send();
    }
</script>
</body>
</html>
