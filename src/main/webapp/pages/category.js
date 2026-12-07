/* =====================================================================
   分类管理：树形表格展示、新增/编辑、排序、启停、删除、展开折叠。
   接口：/api/categories、/api/categories/tree
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;

    /** 当前树数据 */
    var treeData = [];
    /** 全部节点扁平化（用于上级分类下拉） */
    var flatNodes = [];
    /** 已展开的节点 id 集合 */
    var expandedIds = {};

    function init() {
        bindEvents();
        loadTree();
    }

    function bindEvents() {
        document.getElementById('btn-add').onclick = function () {
            openEditModal(null, 0);
        };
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
        document.getElementById('btn-save').onclick = saveCategory;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () {
                CmsCommon.closeModal(el.getAttribute('data-close'));
            };
        });
    }

    /** 加载分类树 */
    function loadTree() {
        CmsRequest.get('/api/categories/tree').then(function (result) {
            treeData = result.data || [];
            flatNodes = [];
            flatten(treeData, 0);
            // 默认展开第一级
            expandedIds = {};
            treeData.forEach(function (n) {
                if (n.children && n.children.length) {
                    expandedIds[n.id] = true;
                }
            });
            renderTree();
            renderParentSelect(null);
        }).catch(function () {
            document.getElementById('category-tbody').innerHTML =
                '<tr><td colspan="9" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function flatten(nodes, depth) {
        if (!nodes) {
            return;
        }
        nodes.forEach(function (node) {
            node._depth = depth;
            flatNodes.push(node);
            if (node.children && node.children.length) {
                flatten(node.children, depth + 1);
            }
        });
    }

    /** 渲染树表格 */
    function renderTree() {
        var tbody = document.getElementById('category-tbody');
        if (!treeData || treeData.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">暂无分类数据</td></tr>';
            return;
        }
        var rows = [];
        collectVisibleRows(treeData, rows, true);
        var html = '';
        rows.forEach(function (node) {
            var hasChildren = node.children && node.children.length > 0;
            var indent = '';
            for (var i = 0; i < node._depth; i++) {
                indent += '<span class="tree-indent" style="width:18px;"></span>';
            }
            var toggle = hasChildren
                ? '<span class="tree-toggle" data-id="' + node.id + '">' + (expandedIds[node.id] ? '▼' : '▶') + '</span>'
                : '<span style="display:inline-block;width:18px;"></span>';
            html += '<tr data-id="' + node.id + '" data-parent="' + (node.parentId || 0) + '">'
                + '<td>' + node.id + '</td>'
                + '<td>' + indent + toggle + escapeHtml(node.categoryName || '-') + '</td>'
                + '<td>' + escapeHtml(node.categoryCode || '-') + '</td>'
                + '<td>' + escapeHtml(node.icon || '-') + '</td>'
                + '<td>' + (node.sortNo || 0) + '</td>'
                + '<td>' + (node.articleCount || 0) + '</td>'
                + '<td>' + CmsCommon.renderDict('commonStatus', node.status) + '</td>'
                + '<td class="col-wrap" style="max-width:200px;">' + escapeHtml(node.description || '-') + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-add-child">新增子分类</button>'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-toggle">' + (node.status === 0 ? '启用' : '停用') + '</button>'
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
            var node = findNodeById(parseInt(tr.getAttribute('data-id'), 10));
            tr.querySelector('.btn-add-child').onclick = function () { openEditModal(null, node.id); };
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(node.id, node.parentId || 0); };
            tr.querySelector('.btn-toggle').onclick = function () { toggleStatus(node); };
            tr.querySelector('.btn-delete').onclick = function () { deleteCategory(node); };
        });
    }

    /** 收集可见节点 */
    function collectVisibleRows(nodes, out, parentExpanded) {
        nodes.forEach(function (node) {
            if (!parentExpanded) {
                return;
            }
            out.push(node);
            var selfExpanded = !!expandedIds[node.id];
            if (node.children && node.children.length) {
                collectVisibleRows(node.children, out, selfExpanded);
            }
        });
    }

    function findNodeById(id) {
        for (var i = 0; i < flatNodes.length; i++) {
            if (flatNodes[i].id === id) {
                return flatNodes[i];
            }
        }
        return null;
    }

    /** 渲染上级分类下拉（排除自身与子孙，避免环） */
    function renderParentSelect(excludeId) {
        var select = document.getElementById('c-parent');
        var html = '<option value="0">作为根分类</option>';
        flatNodes.forEach(function (node) {
            if (node.id === excludeId) {
                return;
            }
            var indent = '';
            for (var i = 0; i < node._depth; i++) {
                indent += '　';
            }
            html += '<option value="' + node.id + '">' + indent + escapeHtml(node.categoryName || '-') + '</option>';
        });
        select.innerHTML = html;
    }

    /** 打开新增/编辑弹窗 */
    function openEditModal(id, parentId) {
        document.getElementById('tip-name').textContent = '';
        renderParentSelect(id);
        if (!id) {
            document.getElementById('category-modal-title').textContent = parentId ? '新增子分类' : '新增根分类';
            document.getElementById('c-id').value = '';
            document.getElementById('c-parent').value = parentId || 0;
            document.getElementById('c-name').value = '';
            document.getElementById('c-code').value = '';
            document.getElementById('c-icon').value = '';
            document.getElementById('c-sort').value = 0;
            document.getElementById('c-status').value = 1;
            document.getElementById('c-desc').value = '';
            CmsCommon.openModal('category-modal');
            return;
        }
        var node = findNodeById(id);
        if (!node) {
            return;
        }
        document.getElementById('category-modal-title').textContent = '编辑分类';
        document.getElementById('c-id').value = node.id;
        document.getElementById('c-parent').value = node.parentId || 0;
        document.getElementById('c-name').value = node.categoryName || '';
        document.getElementById('c-code').value = node.categoryCode || '';
        document.getElementById('c-icon').value = node.icon || '';
        document.getElementById('c-sort').value = node.sortNo || 0;
        document.getElementById('c-status').value = node.status == null ? 1 : node.status;
        document.getElementById('c-desc').value = node.description || '';
        CmsCommon.openModal('category-modal');
    }

    function saveCategory() {
        var name = document.getElementById('c-name').value.trim();
        if (!name) {
            document.getElementById('tip-name').textContent = '分类名称不能为空';
            return;
        }
        var id = document.getElementById('c-id').value;
        var payload = {
            parentId: parseInt(document.getElementById('c-parent').value, 10) || 0,
            categoryName: name,
            categoryCode: document.getElementById('c-code').value.trim(),
            icon: document.getElementById('c-icon').value.trim(),
            sortNo: parseInt(document.getElementById('c-sort').value, 10) || 0,
            status: parseInt(document.getElementById('c-status').value, 10),
            description: document.getElementById('c-desc').value.trim()
        };
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/categories', payload);
        } else {
            promise = CmsRequest.post('/api/categories', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('category-modal');
            loadTree();
        }).catch(function () {});
    }

    /** 启停切换 */
    function toggleStatus(node) {
        var next = node.status === 1 ? 0 : 1;
        var text = next === 1 ? '启用' : '停用';
        CmsCommon.confirm('确认要' + text + '分类「' + (node.categoryName || '') + '」吗？', text + '确认').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.put('/api/categories/' + node.id + '/status', { status: next }).then(function () {
                CmsCommon.toast(text + '成功', 'success');
                loadTree();
            }).catch(function () {});
        });
    }

    /** 删除分类 */
    function deleteCategory(node) {
        if (node.children && node.children.length) {
            CmsCommon.toast('该分类下存在子分类，请先删除子分类', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除分类「' + (node.categoryName || '') + '」吗？删除后不可恢复。', '删除确认').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.del('/api/categories/' + node.id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadTree();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
