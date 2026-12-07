/* =====================================================================
   权限管理：树表展示、新增/编辑、删除。
   接口：/api/permissions/tree、/api/permissions
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;

    var treeData = [];
    var flatNodes = [];
    var expandedIds = {};

    var TYPE_MAP = {
        1: ['目录', 'badge-primary'],
        2: ['菜单', 'badge-success'],
        3: ['按钮', 'badge-warning']
    };

    function init() {
        bindEvents();
        loadTree();
    }

    function bindEvents() {
        document.getElementById('btn-add').onclick = function () { openEditModal(null, 0); };
        document.getElementById('btn-expand').onclick = function () {
            expandedIds = {};
            flatNodes.forEach(function (n) {
                if (n.children && n.children.length) {
                    expandedIds[n.id] = true;
                }
            });
            renderTree();
        };
        document.getElementById('btn-collapse').onclick = function () {
            expandedIds = {};
            renderTree();
        };
        document.getElementById('btn-save').onclick = savePerm;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    function loadTree() {
        CmsRequest.get('/api/permissions/tree').then(function (result) {
            treeData = result.data || [];
            flatNodes = [];
            flatten(treeData, 0);
            expandedIds = {};
            treeData.forEach(function (n) {
                if (n.children && n.children.length) {
                    expandedIds[n.id] = true;
                }
            });
            renderTree();
            renderParentSelect(null);
        }).catch(function () {
            document.getElementById('perm-tbody').innerHTML =
                '<tr><td colspan="9" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function flatten(nodes, depth) {
        if (!nodes) { return; }
        nodes.forEach(function (node) {
            node._depth = depth;
            flatNodes.push(node);
            if (node.children && node.children.length) {
                flatten(node.children, depth + 1);
            }
        });
    }

    function typeBadge(type) {
        var item = TYPE_MAP[type];
        if (!item) {
            return '<span class="badge badge-gray">未知</span>';
        }
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    function renderTree() {
        var tbody = document.getElementById('perm-tbody');
        if (!treeData || treeData.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">暂无权限数据</td></tr>';
            return;
        }
        var rows = [];
        collectRows(treeData, rows, true);
        var html = '';
        rows.forEach(function (node) {
            var hasChildren = node.children && node.children.length > 0;
            var indent = '';
            for (var i = 0; i < node._depth; i++) {
                indent += '<span style="display:inline-block;width:18px;"></span>';
            }
            var toggle = hasChildren
                ? '<span class="tree-toggle" data-id="' + node.id + '">' + (expandedIds[node.id] ? '▼' : '▶') + '</span>'
                : '<span style="display:inline-block;width:18px;"></span>';
            html += '<tr data-id="' + node.id + '">'
                + '<td>' + node.id + '</td>'
                + '<td>' + indent + toggle + escapeHtml(node.permissionName || '-') + '</td>'
                + '<td><span class="badge badge-gray">' + escapeHtml(node.permissionCode || '-') + '</span></td>'
                + '<td>' + typeBadge(node.permissionType) + '</td>'
                + '<td>' + escapeHtml(node.path || '-') + '</td>'
                + '<td>' + escapeHtml(node.component || '-') + '</td>'
                + '<td>' + (node.sortNo || 0) + '</td>'
                + '<td>' + (node.visible === 0 ? '<span class="badge badge-gray">隐藏</span>' : '<span class="badge badge-success">显示</span>') + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-add-child">新增子项</button>'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('.tree-toggle').forEach(function (el) {
            el.onclick = function () {
                var id = parseInt(el.getAttribute('data-id'), 10);
                if (expandedIds[id]) {
                    delete expandedIds[id];
                } else {
                    expandedIds[id] = true;
                }
                renderTree();
            };
        });
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var node = findById(parseInt(tr.getAttribute('data-id'), 10));
            tr.querySelector('.btn-add-child').onclick = function () { openEditModal(null, node.id); };
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(node.id, node.parentId || 0); };
            tr.querySelector('.btn-delete').onclick = function () { deletePerm(node); };
        });
    }

    function collectRows(nodes, out, parentOpen) {
        nodes.forEach(function (node) {
            if (!parentOpen) { return; }
            out.push(node);
            var selfOpen = !!expandedIds[node.id];
            if (node.children && node.children.length) {
                collectRows(node.children, out, selfOpen);
            }
        });
    }

    function findById(id) {
        for (var i = 0; i < flatNodes.length; i++) {
            if (flatNodes[i].id === id) { return flatNodes[i]; }
        }
        return null;
    }

    function renderParentSelect(excludeId) {
        var select = document.getElementById('p-parent');
        var html = '<option value="0">作为根权限</option>';
        flatNodes.forEach(function (node) {
            if (node.id === excludeId) { return; }
            var indent = '';
            for (var i = 0; i < node._depth; i++) { indent += '　'; }
            html += '<option value="' + node.id + '">' + indent + escapeHtml(node.permissionName || '-') + '</option>';
        });
        select.innerHTML = html;
    }

    function openEditModal(id, parentId) {
        document.getElementById('tip-name').textContent = '';
        renderParentSelect(id);
        if (!id) {
            document.getElementById('perm-modal-title').textContent = parentId ? '新增子权限' : '新增根权限';
            document.getElementById('p-id').value = '';
            document.getElementById('p-parent').value = parentId || 0;
            document.getElementById('p-name').value = '';
            document.getElementById('p-type').value = 1;
            document.getElementById('p-code').value = '';
            document.getElementById('p-path').value = '';
            document.getElementById('p-component').value = '';
            document.getElementById('p-icon').value = '';
            document.getElementById('p-sort').value = 0;
            document.getElementById('p-visible').value = 1;
            CmsCommon.openModal('perm-modal');
            return;
        }
        var node = findById(id);
        if (!node) { return; }
        document.getElementById('perm-modal-title').textContent = '编辑权限';
        document.getElementById('p-id').value = node.id;
        document.getElementById('p-parent').value = node.parentId || 0;
        document.getElementById('p-name').value = node.permissionName || '';
        document.getElementById('p-type').value = node.permissionType == null ? 1 : node.permissionType;
        document.getElementById('p-code').value = node.permissionCode || '';
        document.getElementById('p-path').value = node.path || '';
        document.getElementById('p-component').value = node.component || '';
        document.getElementById('p-icon').value = node.icon || '';
        document.getElementById('p-sort').value = node.sortNo || 0;
        document.getElementById('p-visible').value = node.visible == null ? 1 : node.visible;
        CmsCommon.openModal('perm-modal');
    }

    function savePerm() {
        var name = document.getElementById('p-name').value.trim();
        var code = document.getElementById('p-code').value.trim();
        var type = parseInt(document.getElementById('p-type').value, 10);
        if (!name) {
            document.getElementById('tip-name').textContent = '权限名称不能为空';
            return;
        }
        // 按钮类型必须有权限编码（用于鉴权），目录/菜单编码可选
        if (type === 3 && !code) {
            CmsCommon.toast('按钮类型权限必须填写权限编码（如 system:user:list）', 'warning');
            return;
        }
        if (code && !/^[a-z:][a-z0-9:_-]*$/i.test(code)) {
            CmsCommon.toast('权限编码只能包含字母、数字、冒号、下划线、短横线', 'warning');
            return;
        }
        var payload = {
            parentId: parseInt(document.getElementById('p-parent').value, 10) || 0,
            permissionName: name,
            permissionType: parseInt(document.getElementById('p-type').value, 10),
            permissionCode: document.getElementById('p-code').value.trim(),
            path: document.getElementById('p-path').value.trim(),
            component: document.getElementById('p-component').value.trim(),
            icon: document.getElementById('p-icon').value.trim(),
            sortNo: parseInt(document.getElementById('p-sort').value, 10) || 0,
            visible: parseInt(document.getElementById('p-visible').value, 10)
        };
        var id = document.getElementById('p-id').value;
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/permissions', payload);
        } else {
            promise = CmsRequest.post('/api/permissions', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('perm-modal');
            loadTree();
        }).catch(function () {});
    }

    function deletePerm(node) {
        if (node.children && node.children.length) {
            CmsCommon.toast('该权限下存在子权限，请先删除子权限', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除权限「' + (node.permissionName || '') + '」吗？', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/permissions/' + node.id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadTree();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
