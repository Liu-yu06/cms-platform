<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty categoryDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑分类' : '新增分类'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 620px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-group { display: flex; flex-direction: column; margin-bottom: 16px; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group select, .form-group textarea {
            padding: 9px 11px; border: 1px solid #d4dae3; border-radius: 6px; font-size: 13px; }
        .form-actions { margin-top: 22px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>${isEdit ? '编辑分类' : '新增分类'}</h2>
    <form id="categoryForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${categoryDetail.id}"></c:if>
        <div class="form-group">
            <label>分类名称</label>
            <input type="text" id="categoryName" value="${categoryDetail.categoryName}">
        </div>
        <div class="form-group">
            <label>分类编码</label>
            <input type="text" id="categoryCode" value="${categoryDetail.categoryCode}">
        </div>
        <div class="form-group">
            <label>父级分类</label>
            <select id="parentId">
                <option value="0" ${(!isEdit and preselectParentId == 0) ? 'selected' : (isEdit and categoryDetail.parentId == 0 ? 'selected' : '')}>
                    顶级分类（作为一级大分类）
                </option>
                <c:forEach items="${parentOptions}" var="opt">
                    <c:if test="${not isEdit or opt.id != categoryDetail.id}">
                        <option value="${opt.id}"
                            ${(!isEdit and preselectParentId == opt.id) ? 'selected' : (isEdit and categoryDetail.parentId == opt.id ? 'selected' : '')}>
                            <c:out value="${opt.categoryName}"/>（<c:out value="${opt.categoryCode}"/>）
                        </option>
                    </c:if>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label>排序号</label>
            <input type="number" id="sortNo" value="${isEdit ? categoryDetail.sortNo : 0}">
        </div>
        <div class="form-group">
            <label>图标</label>
            <input type="text" id="icon" value="${categoryDetail.icon}">
        </div>
        <div class="form-group">
            <label>描述</label>
            <textarea id="description" rows="3">${categoryDetail.description}</textarea>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    function submitForm() {
        var edit = ${isEdit ? 'true' : 'false'};
        var payload = {
            categoryName: document.getElementById('categoryName').value.trim(),
            categoryCode: document.getElementById('categoryCode').value.trim(),
            parentId: parseInt(document.getElementById('parentId').value || '0', 10),
            sortNo: parseInt(document.getElementById('sortNo').value || '0', 10),
            icon: document.getElementById('icon').value.trim(),
            description: document.getElementById('description').value.trim()
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/categories', true);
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
        window.location.href = '${ctx}/content/categories';
    }
</script>
</body>
</html>
