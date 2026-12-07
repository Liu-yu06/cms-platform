<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty permissionDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑权限节点' : '新增权限节点'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 680px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-group { display: flex; flex-direction: column; margin-bottom: 16px; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group select, .form-group textarea {
            padding: 9px 11px; border: 1px solid #d4dae3; border-radius: 6px; font-size: 13px; }
        .form-row { display: flex; gap: 14px; }
        .form-row .form-group { flex: 1; }
        .form-actions { margin-top: 22px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
        .tip { font-size: 12px; color: #98a2b0; margin-top: 4px; }
    </style>
</head>
<body>
<div class="panel">
    <h2>${isEdit ? '编辑权限节点' : '新增权限节点'}</h2>
    <form id="permissionForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${permissionDetail.id}"></c:if>
        <div class="form-row">
            <div class="form-group">
                <label>父级 ID</label>
                <input type="number" id="parentId"
                       value="${isEdit ? permissionDetail.parentId : (empty param.parentId ? 0 : param.parentId)}">
                <span class="tip">顶层节点填 0，子节点填写所属目录或菜单的 ID</span>
            </div>
            <div class="form-group">
                <label>节点类型</label>
                <select id="permissionType">
                    <option value="1" ${permissionDetail.permissionType == 1 ? 'selected' : ''}>目录</option>
                    <option value="2" ${permissionDetail.permissionType == 2 ? 'selected' : ''}>菜单</option>
                    <option value="3" ${permissionDetail.permissionType == 3 ? 'selected' : ''}>按钮</option>
                </select>
            </div>
        </div>
        <div class="form-group">
            <label>权限名称</label>
            <input type="text" id="permissionName" value="${permissionDetail.permissionName}"
                   placeholder="如：用户管理">
        </div>
        <div class="form-group">
            <label>权限标识</label>
            <input type="text" id="permissionCode" value="${permissionDetail.permissionCode}"
                   placeholder="如 system:user:add，目录级可留空">
        </div>
        <div class="form-row">
            <div class="form-group">
                <label>前端路由地址</label>
                <input type="text" id="path" value="${permissionDetail.path}"
                       placeholder="如 /system/users">
            </div>
            <div class="form-group">
                <label>前端组件路径</label>
                <input type="text" id="component" value="${permissionDetail.component}"
                       placeholder="如 system/user">
            </div>
        </div>
        <div class="form-row">
            <div class="form-group">
                <label>菜单图标</label>
                <input type="text" id="icon" value="${permissionDetail.icon}"
                       placeholder="图标名称，按钮级可留空">
            </div>
            <div class="form-group">
                <label>显示排序</label>
                <input type="number" id="sortNo"
                       value="${isEdit ? permissionDetail.sortNo : (empty param.sortNo ? 0 : param.sortNo)}">
            </div>
        </div>
        <div class="form-row">
            <div class="form-group">
                <label>是否可见</label>
                <select id="visible">
                    <option value="1" ${permissionDetail.visible == 1 ? 'selected' : ''}>显示</option>
                    <option value="0" ${permissionDetail.visible == 0 ? 'selected' : ''}>隐藏</option>
                </select>
            </div>
            <div class="form-group">
                <label>状态</label>
                <select id="status">
                    <option value="1" ${permissionDetail.status == 1 ? 'selected' : ''}>启用</option>
                    <option value="0" ${permissionDetail.status == 0 ? 'selected' : ''}>停用</option>
                </select>
            </div>
        </div>
        <div class="form-group">
            <label>备注</label>
            <textarea id="remark" rows="3">${permissionDetail.remark}</textarea>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    /**
     * 提交权限节点：编辑走 PUT，新增走 POST，成功后返回权限树。
     */
    function submitForm() {
        var edit = ${isEdit ? 'true' : 'false'};
        var name = document.getElementById('permissionName').value.trim();
        if (name === '') {
            alert('权限名称不能为空');
            return;
        }
        var payload = {
            parentId: parseInt(document.getElementById('parentId').value || '0', 10),
            permissionName: name,
            permissionCode: document.getElementById('permissionCode').value.trim(),
            permissionType: parseInt(document.getElementById('permissionType').value, 10),
            path: document.getElementById('path').value.trim(),
            component: document.getElementById('component').value.trim(),
            icon: document.getElementById('icon').value.trim(),
            sortNo: parseInt(document.getElementById('sortNo').value || '0', 10),
            visible: parseInt(document.getElementById('visible').value, 10),
            status: parseInt(document.getElementById('status').value, 10),
            remark: document.getElementById('remark').value.trim()
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/permissions', true);
        request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
        request.onreadystatechange = function () {
            if (request.readyState === 4) {
                if (request.status === 200) {
                    var result = JSON.parse(request.responseText);
                    if (result.code === 200) {
                        goBack();
                    } else {
                        alert(result.message || '保存失败');
                    }
                } else {
                    alert('网络或服务异常，状态码：' + request.status);
                }
            }
        };
        request.send(JSON.stringify(payload));
    }

    /**
     * 返回权限树页面。
     */
    function goBack() {
        window.location.href = '${ctx}/system/permissions';
    }
</script>
</body>
</html>
