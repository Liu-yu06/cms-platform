<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty articleDetail}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${isEdit ? '编辑文章' : '撰写文章'}</title>
    <link rel="stylesheet" href="${ctx}/static/css/common.css">
    <style>
        body { margin: 0; padding: 22px; background: #f4f6f9; font-family: "Microsoft YaHei", Arial; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; max-width: 900px;
                 box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel h2 { margin: 0 0 22px; font-size: 17px; }
        .form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 20px; }
        .form-group { display: flex; flex-direction: column; }
        .form-group.full { grid-column: 1 / 3; }
        .form-group label { font-size: 13px; color: #4a5568; margin-bottom: 6px; }
        .form-group input, .form-group select, .form-group textarea {
            padding: 9px 11px; border: 1px solid #d4dae3; border-radius: 6px; font-size: 13px; }
        .tag-box { display: flex; flex-wrap: wrap; gap: 8px; }
        .tag-pick { padding: 5px 12px; border: 1px solid #d4dae3; border-radius: 14px;
                    font-size: 12px; cursor: pointer; background: #f8fafc; }
        .tag-pick.on { background: #3563e9; color: #fff; border-color: #3563e9; }
        .form-actions { margin-top: 24px; display: flex; gap: 12px; }
        .btn { padding: 9px 22px; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
        .btn-primary { background: #3563e9; color: #fff; }
        .btn-cancel { background: #eef2f7; color: #4a5568; }
    </style>
</head>
<body>
<div class="panel">
    <h2>${isEdit ? '编辑文章' : '撰写文章'}</h2>
    <form id="articleForm">
        <c:if test="${isEdit}"><input type="hidden" id="id" value="${articleDetail.id}"></c:if>
        <div class="form-grid">
            <div class="form-group full">
                <label>文章标题</label>
                <input type="text" id="title" value="${articleDetail.title}">
            </div>
            <div class="form-group">
                <label>所属分类</label>
                <select id="categoryId"></select>
            </div>
            <div class="form-group">
                <label>文章类型</label>
                <select id="articleType">
                    <option value="1" ${articleDetail.articleType == 1 ? 'selected' : ''}>原创</option>
                    <option value="2" ${articleDetail.articleType == 2 ? 'selected' : ''}>转载</option>
                    <option value="3" ${articleDetail.articleType == 3 ? 'selected' : ''}>翻译</option>
                </select>
            </div>
            <div class="form-group">
                <label>封面图地址</label>
                <input type="text" id="coverImage" value="${articleDetail.coverImage}">
            </div>
            <div class="form-group">
                <label>是否推荐</label>
                <select id="isRecommend">
                    <option value="0" ${articleDetail.isRecommend == 0 ? 'selected' : ''}>否</option>
                    <option value="1" ${articleDetail.isRecommend == 1 ? 'selected' : ''}>是</option>
                </select>
            </div>
            <div class="form-group full">
                <label>标签（可多选）</label>
                <div class="tag-box" id="tagBox"></div>
            </div>
            <div class="form-group full">
                <label>摘要</label>
                <textarea id="summary" rows="2">${articleDetail.summary}</textarea>
            </div>
            <div class="form-group full">
                <label>正文内容</label>
                <textarea id="content" rows="12">${articleDetail.content}</textarea>
            </div>
        </div>
        <div class="form-actions">
            <button type="button" class="btn btn-primary" onclick="submitForm()">保存草稿</button>
            <button type="button" class="btn btn-cancel" onclick="goBack()">返回</button>
        </div>
    </form>
</div>
<script>
    var selectedTags = [];

    function loadCategories() {
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/categories/tree', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                var select = document.getElementById('categoryId');
                walkTree(result.data, select, 0);
            }
        };
        request.send();
    }

    function walkTree(nodes, select, depth) {
        nodes.forEach(function (node) {
            var option = document.createElement('option');
            option.value = node.id;
            option.textContent = new Array(depth + 1).join('　') + node.categoryName;
            if (${isEdit ? 'true' : 'false'} && node.id === ${isEdit ? articleDetail.categoryId : '0'}) {
                option.selected = true;
            }
            select.appendChild(option);
            if (node.children && node.children.length) {
                walkTree(node.children, select, depth + 1);
            }
        });
    }

    function loadTags() {
        var request = new XMLHttpRequest();
        request.open('GET', '${ctx}/api/tags?pageSize=100', true);
        request.onreadystatechange = function () {
            if (request.readyState === 4 && request.status === 200) {
                var result = JSON.parse(request.responseText);
                var box = document.getElementById('tagBox');
                result.data.list.forEach(function (tag) {
                    var span = document.createElement('span');
                    span.className = 'tag-pick';
                    span.textContent = tag.tagName;
                    span.dataset.id = tag.id;
                    span.onclick = function () { toggleTag(tag.id, span); };
                    box.appendChild(span);
                });
            }
        };
        request.send();
    }

    function toggleTag(id, element) {
        var index = selectedTags.indexOf(id);
        if (index >= 0) {
            selectedTags.splice(index, 1);
            element.classList.remove('on');
        } else {
            selectedTags.push(id);
            element.classList.add('on');
        }
    }

    function submitForm() {
        var edit = ${isEdit ? 'true' : 'false'};
        var payload = {
            title: document.getElementById('title').value.trim(),
            categoryId: parseInt(document.getElementById('categoryId').value, 10),
            articleType: parseInt(document.getElementById('articleType').value, 10),
            coverImage: document.getElementById('coverImage').value.trim(),
            isRecommend: parseInt(document.getElementById('isRecommend').value, 10),
            summary: document.getElementById('summary').value.trim(),
            content: document.getElementById('content').value.trim(),
            tagIds: selectedTags
        };
        if (edit) {
            payload.id = parseInt(document.getElementById('id').value, 10);
        }
        var request = new XMLHttpRequest();
        request.open(edit ? 'PUT' : 'POST', '${ctx}/api/articles', true);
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
        window.location.href = '${ctx}/content/articles';
    }

    loadCategories();
    loadTags();
</script>
</body>
</html>
