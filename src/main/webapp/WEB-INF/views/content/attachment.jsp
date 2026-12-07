<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="cms" uri="http://cms.cms.com/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>附件管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 18px; font-size: 17px; color: #2d3748; }
        .filter-bar { display: flex; gap: 12px; margin-bottom: 18px; flex-wrap: wrap; }
        .filter-bar input { padding: 8px 10px; border: 1px solid #d4dae3; border-radius: 5px; font-size: 13px; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; }
        .btn-primary { background: #3563e9; color: #fff; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 11px 10px; text-align: left; border-bottom: 1px solid #eef1f5; }
        th { background: #f8fafc; color: #5a6573; font-weight: 600; }
        tr:hover td { background: #fafcfe; }
        .file-name { max-width: 240px; }
        .file-name a { color: #3563e9; text-decoration: none; }
        .file-name a:hover { text-decoration: underline; }
        .ext-badge { display: inline-block; padding: 2px 8px; background: #f0f3f7; border-radius: 4px; font-size: 11px; color: #5a6573; text-transform: uppercase; }
        .pagination { margin-top: 18px; display: flex; gap: 6px; align-items: center; justify-content: flex-end; font-size: 13px; }
        .pagination a, .pagination span { padding: 6px 11px; border: 1px solid #d4dae3; border-radius: 5px; text-decoration: none; color: #3563e9; }
        .pagination .current { background: #3563e9; color: #fff; border-color: #3563e9; }
        .pagination .disabled { color: #aab2bd; background: #f7f9fb; }
        .total-info { margin-right: auto; color: #6b7686; }
        .op-cell { white-space: nowrap; }
        .op-link { color: #3563e9; text-decoration: none; margin-right: 10px; font-size: 13px; }
        .op-link:hover { text-decoration: underline; }
        .op-danger { color: #dc2626; margin-right: 0; }
        .list-head { display: flex; justify-content: space-between; align-items: center; margin: 0 0 18px; }
        .list-head h2 { font-size: 17px; color: #2d3748; }
        .upload-area { display: flex; align-items: center; gap: 8px; font-size: 13px; }
        .upload-area input[type=number], .upload-area input[type=file] { padding: 6px 8px; border: 1px solid #d4dae3; border-radius: 5px; font-size: 13px; background: #fff; }
    </style>
</head>
<body>
<div class="panel">
    <div class="list-head">
        <h2 style="margin:0;">附件管理</h2>
        <span class="upload-area">
            <input type="number" name="uploadArticleId" id="uploadArticleId" min="1" placeholder="所属文章ID（选填）" style="width:170px;">
            <input type="file" id="uploadFile" style="font-size:13px;">
            <button type="button" class="btn btn-primary" onclick="uploadAttachment()">上传附件</button>
        </span>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/content/attachments">
        <input type="text" name="fileName" value="${query.fileName}" placeholder="文件名">
        <button type="submit" class="btn btn-primary">查询</button>
    </form>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>文件名</th>
            <th>类型</th>
            <th>扩展名</th>
            <th>大小</th>
            <th>MIME</th>
            <th>所属文章</th>
            <th>上传人</th>
            <th>下载次数</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="file">
            <tr>
                <td><c:out value="${file.id}"/></td>
                <td class="file-name"><a href="${ctx}/content/attachments/${file.id}/detail"><c:out value="${file.fileName}"/></a></td>
                <td><c:out value="${file.fileTypeLabel}"/></td>
                <td><span class="ext-badge"><c:out value="${file.fileExt}"/></span></td>
                <td><c:out value="${file.fileSizeText}"/></td>
                <td><c:out value="${file.mimeType}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${not empty file.articleId}">
                            <a href="${ctx}/content/articles/${file.articleId}/detail"
                               title="查看所属文章"><c:out value="${empty file.articleTitle ? file.articleId : file.articleTitle}"/></a>
                        </c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${empty file.uploadUserName ? file.uploadUserId : file.uploadUserName}"/></td>
                <td><c:out value="${file.downloadCount}"/></td>
                <td class="op-cell">
                    <a class="op-link" href="${ctx}/content/attachments/${file.id}/detail">下载</a>
                    <cms:auth permission="content:attachment:delete"><a class="op-link op-danger" href="javascript:void(0);"
                       onclick="deleteAttachment(${file.id})">删除</a></cms:auth>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="10" style="text-align:center;color:#98a2b0;padding:30px;">暂无数据</td></tr>
        </c:if>
        </tbody>
    </table>

    <div class="pagination">
        <span class="total-info">共 ${page.total} 条，第 ${page.pageNum} / ${page.pages} 页</span>
        <c:choose>
            <c:when test="${page.pageNum > 1}">
                <a href="${ctx}/content/attachments?pageNum=${page.pageNum - 1}&fileName=${query.fileName}">上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">上一页</span></c:otherwise>
        </c:choose>
        <span class="current">${page.pageNum}</span>
        <c:choose>
            <c:when test="${page.pageNum < page.pages}">
                <a href="${ctx}/content/attachments?pageNum=${page.pageNum + 1}&fileName=${query.fileName}">下一页</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页</span></c:otherwise>
        </c:choose>
    </div>
</div>
<script>
    /**
     * 上传附件：以 multipart/form-data 提交文件，成功后刷新列表。
     */
    function uploadAttachment() {
        var fileInput = document.getElementById('uploadFile');
        if (!fileInput.files || fileInput.files.length === 0) {
            alert('请先选择要上传的文件');
            return;
        }
        var articleIdText = document.getElementById('uploadArticleId').value.trim();
        var formData = new FormData();
        formData.append('file', fileInput.files[0]);
        if (articleIdText) {
            formData.append('articleId', articleIdText);
        }
        var request = new XMLHttpRequest();
        request.open('POST', '${ctx}/api/attachments/upload', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                var result = null;
                try {
                    result = JSON.parse(request.responseText);
                } catch (e) {
                    result = null;
                }
                if (request.status === 200 && result && result.code === 200) {
                    window.location.reload();
                } else {
                    alert((result && result.message) || ('上传失败，状态码：' + request.status));
                }
            }
        };
        request.send(formData);
    }

    /**
     * 删除附件：确认后调用 DELETE 接口，成功后刷新。
     */
    function deleteAttachment(id) {
        if (!confirm('确定要删除该附件吗？物理文件记录将一并移除。')) {
            return;
        }
        var request = new XMLHttpRequest();
        request.open('DELETE', '${ctx}/api/attachments/' + id, true);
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
