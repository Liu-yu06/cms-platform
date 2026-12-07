<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>附件详情</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .detail-head { display: flex; justify-content: space-between; align-items: center; margin: 0 0 18px; }
        .detail-head h2 { margin: 0; font-size: 17px; color: #2d3748; }
        .btn { padding: 8px 16px; border: none; border-radius: 5px; cursor: pointer; font-size: 13px; text-decoration: none; display: inline-block; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-plain { background: #eef2f7; color: #4a5568; }
        .btn[disabled] { background: #e4e8ee; color: #9aa4b2; cursor: not-allowed; }
        .file-card { display: flex; align-items: center; gap: 16px; background: #f6f9fc; border: 1px solid #e3eaf2; border-radius: 8px; padding: 16px 18px; margin-bottom: 18px; }
        .file-icon { width: 52px; height: 52px; border-radius: 10px; background: #eef3ff; color: #3563e9; font-size: 12px; font-weight: 700; text-transform: uppercase; display: flex; align-items: center; justify-content: center; }
        .file-main { flex: 1; min-width: 0; }
        .file-name { font-size: 16px; font-weight: 600; color: #2d3748; word-break: break-all; }
        .file-sub { color: #6b7686; font-size: 13px; margin-top: 4px; }
        .store-badge { display: inline-block; margin-left: 8px; padding: 2px 9px; border-radius: 10px; font-size: 12px; }
        .store-ok { background: #ecfdf5; color: #16a34a; }
        .store-missing { background: #fef2f2; color: #dc2626; }
        .info-table { width: 100%; border-collapse: collapse; font-size: 13px; margin-bottom: 18px; }
        .info-table th, .info-table td { padding: 11px 12px; border: 1px solid #eef1f5; text-align: left; }
        .info-table th { width: 150px; background: #f8fafc; color: #5a6573; font-weight: 600; }
        .info-table a { color: #3563e9; }
        .section-title { font-size: 14px; font-weight: 600; color: #2d3748; margin: 4px 0 10px; }
        .op-area .btn { margin-left: 8px; }
    </style>
</head>
<body>
<div class="panel">
    <div class="detail-head">
        <h2>附件详情</h2>
        <a class="btn btn-plain" href="${ctx}/content/attachments">返回附件列表</a>
    </div>

    <div class="file-card">
        <div class="file-icon"><c:out value="${empty attachment.fileExt ? 'file' : attachment.fileExt}"/></div>
        <div class="file-main">
            <div class="file-name">
                <c:out value="${attachment.fileName}"/>
                <c:choose>
                    <c:when test="${attachment.stored}">
                        <span class="store-badge store-ok">文件已存储</span>
                    </c:when>
                    <c:otherwise>
                        <span class="store-badge store-missing">文件未存储</span>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="file-sub">
                <c:out value="${attachment.fileTypeLabel}"/> · <c:out value="${attachment.fileSizeText}"/> ·
                MIME：<c:out value="${empty attachment.mimeType ? 'application/octet-stream' : attachment.mimeType}"/>
            </div>
        </div>
        <div class="op-area">
            <c:choose>
                <c:when test="${attachment.stored}">
                    <button type="button" class="btn btn-primary" id="downloadBtn"
                            data-name="<c:out value="${attachment.fileName}"/>"
                            onclick="downloadAttachment(${attachment.id}, this.getAttribute('data-name'))">
                        下载文件
                    </button>
                </c:when>
                <c:otherwise>
                    <button type="button" class="btn" disabled title="该附件为历史记录，物理文件未上传到存储目录">下载文件</button>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="section-title">基本信息</div>
    <table class="info-table">
        <tr><th>附件 ID</th><td><c:out value="${attachment.id}"/></td></tr>
        <tr><th>文件类型</th><td><c:out value="${attachment.fileTypeLabel}"/>（编码 <c:out value="${attachment.fileType}"/>）</td></tr>
        <tr><th>扩展名</th><td><c:out value="${attachment.fileExt}"/></td></tr>
        <tr><th>文件大小</th><td><c:out value="${attachment.fileSizeText}"/>（<c:out value="${attachment.fileSize}"/> 字节）</td></tr>
        <tr><th>上传人</th><td><c:out value="${attachment.uploadUserName}"/>（用户 ID：<c:out value="${attachment.uploadUserId}"/>）</td></tr>
        <tr><th>上传时间</th><td><fmt:formatDate value="${attachment.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td></tr>
        <tr><th>下载次数</th><td id="downloadCount"><c:out value="${attachment.downloadCount}"/></td></tr>
        <tr>
            <th>所属文章</th>
            <td>
                <c:choose>
                    <c:when test="${not empty attachment.articleId}">
                        <a href="${ctx}/content/articles/${attachment.articleId}/detail">
                            <c:out value="${empty attachment.articleTitle ? '（文章标题为空）' : attachment.articleTitle}"/>
                        </a>
                        （文章 ID：<c:out value="${attachment.articleId}"/>）
                    </c:when>
                    <c:otherwise>未关联文章</c:otherwise>
                </c:choose>
            </td>
        </tr>
        <tr><th>访问地址</th><td><c:out value="${empty attachment.fileUrl ? '-' : attachment.fileUrl}"/></td></tr>
    </table>
</div>
<script>
    /**
     * 下载附件：以 XHR 获取文件流，成功后交给浏览器保存，并把下载次数加一。
     */
    function downloadAttachment(id, fileName) {
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/attachments/' + id + '/file', true);
        request.responseType = 'blob';
        request.onload = function () {
            if (request.status === 200) {
                // 业务异常时统一响应为 JSON（HTTP 状态仍为 200），需先识别再当作文件保存
                var contentType = request.getResponseHeader('Content-Type') || '';
                if (contentType.indexOf('application/json') !== -1) {
                    var reader = new FileReader();
                    reader.onload = function () {
                        var result = null;
                        try {
                            result = JSON.parse(reader.result);
                        } catch (e) {
                            result = null;
                        }
                        alert((result && result.message) || '下载失败');
                    };
                    reader.readAsText(request.response);
                    return;
                }
                var url = window.URL.createObjectURL(request.response);
                var link = document.createElement('a');
                link.href = url;
                link.download = fileName || ('attachment-' + id);
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                window.URL.revokeObjectURL(url);
                var countEl = document.getElementById('downloadCount');
                if (countEl) {
                    countEl.textContent = parseInt(countEl.textContent, 10) + 1;
                }
            } else {
                showDownloadError(request.response, '下载失败，状态码：' + request.status);
            }
        };
        request.onerror = function () {
            alert('网络异常，下载失败');
        };
        request.send();
    }

    /**
     * 把接口返回的 JSON 错误体转换为提示信息。
     */
    function showDownloadError(blob, fallback) {
        var reader = new FileReader();
        reader.onload = function () {
            var result = null;
            try {
                result = JSON.parse(reader.result);
            } catch (e) {
                result = null;
            }
            alert((result && result.message) || fallback);
        };
        reader.readAsText(blob);
    }
</script>
</body>
</html>
