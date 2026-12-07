/* =====================================================================
   用户管理：搜索、分页、新增/编辑、停用启用、重置密码、分配角色、删除。
   接口：/api/users、/api/roles/options
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, username: '', nickname: '', phone: '', status: '' };
    var allRoles = [];
    var currentUserId = null;

    function init() {
        bindEvents();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.username = document.getElementById('q-username').value.trim();
            queryState.nickname = document.getElementById('q-nickname').value.trim();
            queryState.phone = document.getElementById('q-phone').value.trim();
            queryState.status = document.getElementById('q-status').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            ['q-username', 'q-nickname', 'q-phone'].forEach(function (id) {
                document.getElementById(id).value = '';
            });
            document.getElementById('q-status').value = '';
            queryState = { pageNum: 1, pageSize: 10, username: '', nickname: '', phone: '', status: '' };
            loadList();
        };
        document.getElementById('btn-add').onclick = function () { openEditModal(null); };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-export').onclick = exportCsv;
        document.getElementById('btn-save').onclick = saveUser;
        document.getElementById('btn-save-roles').onclick = saveRoles;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    /** 当前页数据缓存，用于导出 */
    var currentList = [];

    function loadList() {
        CmsRequest.get('/api/users', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            currentList = page.list || [];
            renderTable(currentList);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('user-tbody').innerHTML =
                '<tr><td colspan="13" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    /** 导出当前页用户为 CSV */
    function exportCsv() {
        if (currentList.length === 0) {
            CmsCommon.toast('当前没有可导出的数据', 'warning');
            return;
        }
        var header = ['ID', '账号', '昵称', '姓名', '性别', '手机号', '邮箱', '部门', '职位', '状态', '最后登录'];
        var rows = [header.join(',')];
        currentList.forEach(function (u) {
            var genderMap = { 0: '未知', 1: '男', 2: '女' };
            rows.push([
                u.id,
                u.username || '',
                '"' + (u.nickname || '').replace(/"/g, '""') + '"',
                '"' + (u.realName || '').replace(/"/g, '""') + '"',
                genderMap[u.gender] || '未知',
                u.phone || '',
                u.email || '',
                u.department || '',
                u.position || '',
                u.status === 1 ? '启用' : '停用',
                formatDate(u.lastLoginTime)
            ].join(','));
        });
        var blob = new Blob(['﻿' + rows.join('\n')], { type: 'text/csv;charset=utf-8;' });
        var url = URL.createObjectURL(blob);
        var link = document.createElement('a');
        link.href = url;
        link.download = 'users-' + Date.now() + '.csv';
        document.body.appendChild(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(url);
        CmsCommon.toast('导出成功', 'success');
    }

    function renderTable(list) {
        var tbody = document.getElementById('user-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="13" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (u) {
            var rolesHtml = '-';
            if (u.roles && u.roles.length) {
                rolesHtml = u.roles.map(function (r) {
                    return '<span class="role-tag">' + escapeHtml(r.roleName || r.name || '') + '</span>';
                }).join('');
            }
            html += '<tr data-id="' + u.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + u.id + '"></td>'
                + '<td>' + u.id + '</td>'
                + '<td>' + escapeHtml(u.username) + '</td>'
                + '<td>' + escapeHtml(u.nickname || '-') + '</td>'
                + '<td>' + escapeHtml(u.realName || '-') + '</td>'
                + '<td>' + CmsCommon.renderDict('gender', u.gender) + '</td>'
                + '<td>' + escapeHtml(u.phone || '-') + '</td>'
                + '<td>' + escapeHtml(u.email || '-') + '</td>'
                + '<td>' + escapeHtml(u.department || '-') + '</td>'
                + '<td>' + rolesHtml + '</td>'
                + '<td>' + CmsCommon.renderDict('commonStatus', u.status) + '</td>'
                + '<td>' + escapeHtml(formatDate(u.lastLoginTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-roles">分配角色</button>'
                + '<button class="btn-link btn-reset-pwd">重置密码</button>'
                + '<button class="btn-link btn-toggle">' + (u.status === 0 ? '启用' : '停用') + '</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(id); };
            tr.querySelector('.btn-roles').onclick = function () { openRoleModal(id); };
            tr.querySelector('.btn-reset-pwd').onclick = function () { resetPassword(id); };
            tr.querySelector('.btn-toggle').onclick = function () { toggleStatus(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteUser(id); };
        });
    }

    function openEditModal(id) {
        ['tip-username', 'tip-password', 'tip-phone', 'tip-email'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        if (!id) {
            document.getElementById('user-modal-title').textContent = '新增用户';
            document.getElementById('row-password').style.display = '';
            document.getElementById('u-id').value = '';
            document.getElementById('u-username').value = '';
            document.getElementById('u-password').value = '';
            document.getElementById('u-username').disabled = false;
            document.getElementById('u-nickname').value = '';
            document.getElementById('u-realname').value = '';
            document.getElementById('u-gender').value = 0;
            document.getElementById('u-phone').value = '';
            document.getElementById('u-email').value = '';
            document.getElementById('u-dept').value = '';
            document.getElementById('u-position').value = '';
            document.getElementById('u-status').value = 1;
            document.getElementById('u-remark').value = '';
            CmsCommon.openModal('user-modal');
            return;
        }
        CmsRequest.get('/api/users/' + id).then(function (result) {
            var u = result.data;
            document.getElementById('user-modal-title').textContent = '编辑用户';
            document.getElementById('row-password').style.display = 'none';
            document.getElementById('u-id').value = u.id;
            document.getElementById('u-username').value = u.username || '';
            document.getElementById('u-username').disabled = true;
            document.getElementById('u-nickname').value = u.nickname || '';
            document.getElementById('u-realname').value = u.realName || '';
            document.getElementById('u-gender').value = u.gender == null ? 0 : u.gender;
            document.getElementById('u-phone').value = u.phone || '';
            document.getElementById('u-email').value = u.email || '';
            document.getElementById('u-dept').value = u.department || '';
            document.getElementById('u-position').value = u.position || '';
            document.getElementById('u-status').value = u.status == null ? 1 : u.status;
            document.getElementById('u-remark').value = u.remark || '';
            CmsCommon.openModal('user-modal');
        }).catch(function () {});
    }

    function validate() {
        var username = document.getElementById('u-username').value.trim();
        var phone = document.getElementById('u-phone').value.trim();
        var email = document.getElementById('u-email').value.trim();
        var ok = true;
        ['tip-username', 'tip-password', 'tip-phone', 'tip-email'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        var isEdit = !!document.getElementById('u-id').value;
        if (!isEdit) {
            if (!username) {
                document.getElementById('tip-username').textContent = '登录账号不能为空';
                ok = false;
            } else if (!/^[A-Za-z0-9_]{3,50}$/.test(username)) {
                document.getElementById('tip-username').textContent = '账号为 3-50 位字母、数字或下划线';
                ok = false;
            }
            var pwd = document.getElementById('u-password').value;
            if (!pwd) {
                document.getElementById('tip-password').textContent = '初始密码不能为空';
                ok = false;
            } else if (pwd.length < 6 || pwd.length > 32) {
                document.getElementById('tip-password').textContent = '密码长度为 6-32 位';
                ok = false;
            }
        }
        if (phone && !/^1[3-9]\d{9}$/.test(phone)) {
            document.getElementById('tip-phone').textContent = '手机号格式不正确';
            ok = false;
        }
        if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            document.getElementById('tip-email').textContent = '邮箱格式不正确';
            ok = false;
        }
        return ok;
    }

    function saveUser() {
        if (!validate()) {
            return;
        }
        var id = document.getElementById('u-id').value;
        var payload = {
            username: document.getElementById('u-username').value.trim(),
            nickname: document.getElementById('u-nickname').value.trim(),
            realName: document.getElementById('u-realname').value.trim(),
            gender: parseInt(document.getElementById('u-gender').value, 10),
            phone: document.getElementById('u-phone').value.trim(),
            email: document.getElementById('u-email').value.trim(),
            department: document.getElementById('u-dept').value.trim(),
            position: document.getElementById('u-position').value.trim(),
            status: parseInt(document.getElementById('u-status').value, 10),
            remark: document.getElementById('u-remark').value.trim()
        };
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/users', payload);
        } else {
            payload.password = document.getElementById('u-password').value;
            promise = CmsRequest.post('/api/users', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('user-modal');
            loadList();
        }).catch(function () {});
    }

    function toggleStatus(id) {
        CmsRequest.get('/api/users/' + id).then(function (result) {
            var u = result.data;
            var next = u.status === 1 ? 0 : 1;
            var text = next === 1 ? '启用' : '停用';
            return CmsCommon.confirm('确认要' + text + '用户「' + (u.username || '') + '」吗？', text + '确认').then(function (ok) {
                if (!ok) { return; }
                return CmsRequest.put('/api/users/' + id + '/status', { status: next });
            });
        }).then(function () {
            if (arguments.length === 0 || arguments[0]) {
                CmsCommon.toast('操作成功', 'success');
                loadList();
            }
        }).catch(function () {});
    }

    function resetPassword(id) {
        CmsCommon.confirm('确认要重置该用户的密码吗？重置后将生成随机密码并发送给用户。', '重置密码').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.post('/api/users/' + id + '/reset-password', {}).then(function (result) {
                var data = result.data || {};
                CmsCommon.toast('密码已重置，新密码：' + (data.newPassword || '已通过邮件发送'), 'success');
            }).catch(function () {});
        });
    }

    function openRoleModal(id) {
        currentUserId = id;
        CmsRequest.get('/api/users/' + id).then(function (result) {
            var u = result.data;
            document.getElementById('role-username').textContent = u.username || '';
            var checkedRoleIds = {};
            (u.roles || []).forEach(function (r) { checkedRoleIds[r.id] = true; });
            return CmsRequest.get('/api/roles/options').then(function (roleResult) {
                allRoles = roleResult.data || [];
                var box = document.getElementById('role-options');
                if (allRoles.length === 0) {
                    box.innerHTML = '<span class="text-muted">暂无可分配角色</span>';
                } else {
                    box.innerHTML = allRoles.map(function (r) {
                        var checked = checkedRoleIds[r.id] ? 'checked' : '';
                        return '<label><input type="checkbox" name="role-check" value="' + r.id + '" ' + checked + '>'
                            + escapeHtml(r.roleName || r.name || '') + ' <span class="text-muted">(' + escapeHtml(r.roleCode || '') + ')</span></label>';
                    }).join('');
                }
                CmsCommon.openModal('role-modal');
            });
        }).catch(function () {});
    }

    function saveRoles() {
        if (!currentUserId) {
            return;
        }
        var roleIds = [];
        document.querySelectorAll('input[name="role-check"]:checked').forEach(function (box) {
            roleIds.push(parseInt(box.value, 10));
        });
        CmsRequest.put('/api/users/' + currentUserId + '/roles', { roleIds: roleIds }).then(function () {
            CmsCommon.toast('角色分配成功', 'success');
            CmsCommon.closeModal('role-modal');
            loadList();
        }).catch(function () {});
    }

    function deleteUser(id) {
        CmsCommon.confirm('确认要删除该用户吗？删除后该用户将无法登录系统。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/users/' + id).then(function () {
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
            CmsCommon.toast('请先勾选要删除的用户', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 个用户吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/users/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
