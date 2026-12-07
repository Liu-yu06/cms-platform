<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty roleDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑角色' : '新增角色'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 640px;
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
    <h2>${isEdit ? '编辑角色' : '新增角色'}</h2>
    <form id="roleForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${roleDetail.id}"></c:if>
        <div class="form-group">
            <label>角色名称</label>
            <input type="text" id="roleName" value="${roleDetail.roleName}">
        </div>
        <div class="form-group">
            <label>角色编码</label>
            <input type="text" id="roleCode" value="${roleDetail.roleCode}">
        </div>
        <div class="form-group">
            <label>显示排序</label>
            <input type="number" id="roleSort" value="${isEdit ? roleDetail.roleSort : 0}">
        </div>
        <div class="form-group">
            <label>数据范围</label>
            <select id="dataScope">
                <option value="1" ${roleDetail.dataScope == 1 ? 'selected' : ''}>全部数据</option>
                <option value="2" ${roleDetail.dataScope == 2 ? 'selected' : ''}>本部门数据</option>
                <option value="3" ${roleDetail.dataScope == 3 ? 'selected' : ''}>仅本人数据</option>
            </select>
        </div>
        <div class="form-group">
            <label>状态</label>
            <select id="status">
                <option value="1" ${roleDetail.status == 1 ? 'selected' : ''}>正常</option>
                <option value="0" ${roleDetail.status == 0 ? 'selected' : ''}>停用</option>
            </select>
        </div>
        <div class="form-group">
            <label>备注</label>
            <textarea id="remark" rows="3">${roleDetail.remark}</textarea>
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
            roleName: document.getElementById('roleName').value.trim(),
            roleCode: document.getElementById('roleCode').value.trim(),
            roleSort: parseInt(document.getElementById('roleSort').value || '0', 10),
            dataScope: parseInt(document.getElementById('dataScope').value, 10),
            status: parseInt(document.getElementById('status').value, 10),
            remark: document.getElementById('remark').value.trim()
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/roles', true);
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
        window.location.href = '${ctx}/system/roles';
    }
</script>
</body>
</html>
