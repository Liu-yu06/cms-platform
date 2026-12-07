<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty tagDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑标签' : '新增标签'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 560px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-group { display: flex; flex-direction: column; margin-bottom: 16px; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group textarea {
            padding: 9px 11px; border: 1px solid #d4dae3; border-radius: 6px; font-size: 13px; }
        .form-actions { margin-top: 22px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
        .color-preview { display: inline-block; width: 16px; height: 16px; border-radius: 50%;
                         vertical-align: middle; margin-left: 8px; border: 1px solid #d4dae3; }
    </style>
</head>
<body>
<div class="panel">
    <h2>${isEdit ? '编辑标签' : '新增标签'}</h2>
    <form id="tagForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${tagDetail.id}"></c:if>
        <div class="form-group">
            <label>标签名称</label>
            <input type="text" id="tagName" value="${tagDetail.tagName}">
        </div>
        <div class="form-group">
            <label>标签颜色（十六进制）<span class="color-preview" id="preview"></span></label>
            <input type="text" id="tagColor" value="${tagDetail.tagColor}" placeholder="#0284c7" oninput="updatePreview()">
        </div>
        <div class="form-group">
            <label>备注</label>
            <textarea id="remark" rows="3">${tagDetail.remark}</textarea>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    function updatePreview() {
        document.getElementById('preview').style.background =
            document.getElementById('tagColor').value || '#95a5a6';
    }

    function submitForm() {
        var edit = ${isEdit ? 'true' : 'false'};
        var payload = {
            tagName: document.getElementById('tagName').value.trim(),
            tagColor: document.getElementById('tagColor').value.trim(),
            remark: document.getElementById('remark').value.trim()
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/tags', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                if (result.code === 200) {
                    goBack();
                } else {
                    alert(result.message || '保存失败');
                }
            }
        };
        request.send(JSON.stringify(payload));
    }

    function goBack() {
        window.location.href = '${ctx}/content/tags';
    }

    updatePreview();
</script>
</body>
</html>
