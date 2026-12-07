/* =====================================================================
   角色管理：搜索、分页、新增/编辑、启停、分配权限树、删除。
   接口：/api/roles、/api/permissions/tree
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;

    var queryState = { pageNum: 1, pageSize: 10, roleName: '', roleCode: '', status: '' };
    var currentRoleId = null;
    var permissionTree = [];

    function init() {
        bindEvents();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.roleName = document.getElementById('q-name').value.trim();
            queryState.roleCode = document.getElementById('q-code').value.trim();
            queryState.status = document.getElementById('q-status').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-name').value = '';
            document.getElementById('q-code').value = '';
            document.getElementById('q-status').value = '';
            queryState = { pageNum: 1, pageSize: 10, roleName: '', roleCode: '', status: '' };
            loadList();
        };
        document.getElementById('btn-add').onclick = function () { openEditModal(null); };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-save').onclick = saveRole;
        document.getElementById('btn-save-perm').onclick = savePermissions;
        document.getElementById('btn-check-all').onclick = function () {
            document.querySelectorAll('#perm-tree input[type="checkbox"]').forEach(function (box) { box.checked = true; });
        };
        document.getElementById('btn-uncheck-all').onclick = function () {
            document.querySelectorAll('#perm-tree input[type="checkbox"]').forEach(function (box) { box.checked = false; });
        };
        document.getElementById('btn-expand-all').onclick = function () {
            document.querySelectorAll('#perm-tree ul').forEach(function (ul) { ul.style.display = ''; });
        };
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    function loadList() {
        CmsRequest.get('/api/roles', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('role-tbody').innerHTML =
                '<tr><td colspan="9" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function dataScopeText(scope) {
        var map = { 1: '全部', 2: '本部门', 3: '本部门及以下', 4: '仅本人', 5: '自定义' };
        return map[scope] || '未知';
    }

    function renderTable(list) {
        var tbody = document.getElementById('role-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (r) {
            html += '<tr data-id="' + r.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + r.id + '"></td>'
                + '<td>' + r.id + '</td>'
                + '<td>' + escapeHtml(r.roleName) + '</td>'
                + '<td><span class="badge badge-primary">' + escapeHtml(r.roleCode || '-') + '</span></td>'
                + '<td>' + (r.roleSort || 0) + '</td>'
                + '<td>' + escapeHtml(dataScopeText(r.dataScope)) + '</td>'
                + '<td>' + CmsCommon.renderDict('commonStatus', r.status) + '</td>'
                + '<td class="col-wrap" style="max-width:200px;">' + escapeHtml(r.remark || '-') + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-perm">分配权限</button>'
                + '<button class="btn-link btn-toggle">' + (r.status === 0 ? '启用' : '停用') + '</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(id); };
            tr.querySelector('.btn-perm').onclick = function () { openPermModal(id); };
            tr.querySelector('.btn-toggle').onclick = function () { toggleStatus(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteRole(id); };
        });
    }

    function openEditModal(id) {
        document.getElementById('tip-name').textContent = '';
        document.getElementById('tip-code').textContent = '';
        if (!id) {
            document.getElementById('role-modal-title').textContent = '新增角色';
            document.getElementById('r-id').value = '';
            document.getElementById('r-name').value = '';
            document.getElementById('r-code').value = '';
            document.getElementById('r-sort').value = 0;
            document.getElementById('r-scope').value = 1;
            document.getElementById('r-status').value = 1;
            document.getElementById('r-remark').value = '';
            CmsCommon.openModal('role-modal');
            return;
        }
        CmsRequest.get('/api/roles/' + id).then(function (result) {
            var r = result.data;
            document.getElementById('role-modal-title').textContent = '编辑角色';
            document.getElementById('r-id').value = r.id;
            document.getElementById('r-name').value = r.roleName || '';
            document.getElementById('r-code').value = r.roleCode || '';
            document.getElementById('r-sort').value = r.roleSort || 0;
            document.getElementById('r-scope').value = r.dataScope == null ? 1 : r.dataScope;
            document.getElementById('r-status').value = r.status == null ? 1 : r.status;
            document.getElementById('r-remark').value = r.remark || '';
            CmsCommon.openModal('role-modal');
        }).catch(function () {});
    }

    function saveRole() {
        var name = document.getElementById('r-name').value.trim();
        var code = document.getElementById('r-code').value.trim();
        var ok = true;
        document.getElementById('tip-name').textContent = '';
        document.getElementById('tip-code').textContent = '';
        if (!name) {
            document.getElementById('tip-name').textContent = '角色名称不能为空';
            ok = false;
        }
        if (!code) {
            document.getElementById('tip-code').textContent = '角色编码不能为空';
            ok = false;
        }
        if (!ok) {
            return;
        }
        var payload = {
            roleName: name,
            roleCode: code,
            roleSort: parseInt(document.getElementById('r-sort').value, 10) || 0,
            dataScope: parseInt(document.getElementById('r-scope').value, 10),
            status: parseInt(document.getElementById('r-status').value, 10),
            remark: document.getElementById('r-remark').value.trim()
        };
        var id = document.getElementById('r-id').value;
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/roles', payload);
        } else {
            promise = CmsRequest.post('/api/roles', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('role-modal');
            loadList();
        }).catch(function () {});
    }

    function toggleStatus(id) {
        CmsRequest.get('/api/roles/' + id).then(function (result) {
            var r = result.data;
            var next = r.status === 1 ? 0 : 1;
            var text = next === 1 ? '启用' : '停用';
            return CmsCommon.confirm('确认要' + text + '角色「' + (r.roleName || '') + '」吗？', text + '确认').then(function (ok) {
                if (!ok) { return null; }
                return CmsRequest.put('/api/roles/' + id + '/status', { status: next });
            });
        }).then(function (res) {
            if (res) {
                CmsCommon.toast('操作成功', 'success');
                loadList();
            }
        }).catch(function () {});
    }

    function deleteRole(id) {
        CmsCommon.confirm('确认要删除该角色吗？已分配此角色的用户将失去该权限。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/roles/' + id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function batchDelete() {
        var ids = [];
        document.querySelectorAll('.row-check:checked').forEach(function (box) {
            ids.push(box.value);
        });
        if (ids.length === 0) {
            CmsCommon.toast('请先勾选要删除的角色', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 个角色吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/roles/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    /** 打开分配权限弹窗 */
    function openPermModal(id) {
        currentRoleId = id;
        CmsRequest.get('/api/roles/' + id).then(function (result) {
            var r = result.data;
            document.getElementById('perm-role-name').textContent = r.roleName || '';
            var checkedIds = {};
            (r.permissionIds || []).forEach(function (pid) { checkedIds[pid] = true; });
            return CmsRequest.get('/api/permissions/tree').then(function (treeResult) {
                permissionTree = treeResult.data || [];
                renderPermTree(permissionTree, checkedIds);
                CmsCommon.openModal('perm-modal');
            });
        }).catch(function () {});
    }

    /** 递归渲染权限树 */
    function renderPermTree(nodes, checkedIds) {
        var box = document.getElementById('perm-tree');
        if (!nodes || nodes.length === 0) {
            box.innerHTML = '<span class="text-muted">暂无可分配权限</span>';
            return;
        }
        var html = '<ul>';
        nodes.forEach(function (node) {
            var checked = checkedIds[node.id] ? 'checked' : '';
            var typeTag = node.permissionType === 1 ? '目录' : (node.permissionType === 2 ? '菜单' : '按钮');
            html += '<li>'
                + '<label><input type="checkbox" class="perm-check" value="' + node.id + '" ' + checked + '>'
                + escapeHtml(node.permissionName || '')
                + ' <span class="text-muted" style="font-size:12px;">[' + typeTag + ']</span>'
                + (node.permissionCode ? ' <span class="badge badge-gray">' + escapeHtml(node.permissionCode) + '</span>' : '')
                + '</label>';
            if (node.children && node.children.length) {
                html += renderPermTreeChildren(node.children, checkedIds);
            }
            html += '</li>';
        });
        html += '</ul>';
        box.innerHTML = html;
    }

    function renderPermTreeChildren(nodes, checkedIds) {
        var html = '<ul>';
        nodes.forEach(function (node) {
            var checked = checkedIds[node.id] ? 'checked' : '';
            var typeTag = node.permissionType === 1 ? '目录' : (node.permissionType === 2 ? '菜单' : '按钮');
            html += '<li>'
                + '<label><input type="checkbox" class="perm-check" value="' + node.id + '" ' + checked + '>'
                + escapeHtml(node.permissionName || '')
                + ' <span class="text-muted" style="font-size:12px;">[' + typeTag + ']</span>'
                + (node.permissionCode ? ' <span class="badge badge-gray">' + escapeHtml(node.permissionCode) + '</span>' : '')
                + '</label>';
            if (node.children && node.children.length) {
                html += renderPermTreeChildren(node.children, checkedIds);
            }
            html += '</li>';
        });
        html += '</ul>';
        return html;
    }

    function savePermissions() {
        if (!currentRoleId) {
            return;
        }
        var permissionIds = [];
        document.querySelectorAll('.perm-check:checked').forEach(function (box) {
            permissionIds.push(parseInt(box.value, 10));
        });
        CmsRequest.put('/api/roles/' + currentRoleId + '/permissions', { permissionIds: permissionIds }).then(function () {
            CmsCommon.toast('权限分配成功', 'success');
            CmsCommon.closeModal('perm-modal');
        }).catch(function () {});
    }

    document.addEventListener('DOMContentLoaded', init);
})();
