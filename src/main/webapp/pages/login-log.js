/* =====================================================================
   登录日志：搜索、分页、删除/批量删除/清空。
   接口：/api/login-logs
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, username: '', loginIp: '', status: '', beginTime: '', endTime: '' };

    function init() {
        bindEvents();
        loadList();
        loadSummary();
    }

    /** 加载登录统计：今日/本月汇总（基于列表接口统计，避免新增后端接口） */
    function loadSummary() {
        var today = formatDate(new Date(), 'yyyy-MM-dd');
        CmsRequest.get('/api/login-logs', { pageNum: 1, pageSize: 200, beginTime: today, endTime: today }).then(function (result) {
            var list = (result.data && result.data.list) || [];
            var success = 0, fail = 0;
            list.forEach(function (log) {
                if (log.status === 1) { success++; } else { fail++; }
            });
            document.getElementById('stat-today-total').textContent = list.length;
            document.getElementById('stat-today-success').textContent = success;
            document.getElementById('stat-today-fail').textContent = fail;
        }).catch(function () {});
        // 本月累计
        var firstDay = formatDate(new Date(), 'yyyy-MM') + '-01';
        CmsRequest.get('/api/login-logs', { pageNum: 1, pageSize: 1, beginTime: firstDay, endTime: today }).then(function (result) {
            document.getElementById('stat-month-total').textContent = (result.data && result.data.total) || 0;
        }).catch(function () {});
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.username = document.getElementById('q-username').value.trim();
            queryState.loginIp = document.getElementById('q-ip').value.trim();
            queryState.status = document.getElementById('q-status').value;
            queryState.beginTime = document.getElementById('q-begin').value;
            queryState.endTime = document.getElementById('q-end').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            ['q-username', 'q-ip'].forEach(function (id) {
                document.getElementById(id).value = '';
            });
            document.getElementById('q-status').value = '';
            document.getElementById('q-begin').value = '';
            document.getElementById('q-end').value = '';
            queryState = { pageNum: 1, pageSize: 10, username: '', loginIp: '', status: '', beginTime: '', endTime: '' };
            loadList();
        };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-clean').onclick = cleanAll;
    }

    function loadList() {
        CmsRequest.get('/api/login-logs', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('log-tbody').innerHTML =
                '<tr><td colspan="11" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function renderTable(list) {
        var tbody = document.getElementById('log-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="11" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (log) {
            var success = log.status === 1;
            var statusBadge = success
                ? '<span class="badge badge-success">成功</span>'
                : '<span class="badge badge-danger">失败</span>';
            html += '<tr data-id="' + log.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + log.id + '"></td>'
                + '<td>' + log.id + '</td>'
                + '<td>' + escapeHtml(log.username || '-') + '</td>'
                + '<td>' + escapeHtml(log.loginIp || '-') + '</td>'
                + '<td>' + escapeHtml(log.loginLocation || '-') + '</td>'
                + '<td>' + escapeHtml(log.browser || '-') + '</td>'
                + '<td>' + escapeHtml(log.os || '-') + '</td>'
                + '<td>' + escapeHtml(log.message || '-') + '</td>'
                + '<td>' + statusBadge + '</td>'
                + '<td>' + escapeHtml(formatDate(log.loginTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-delete').onclick = function () { deleteOne(id); };
        });
    }

    function deleteOne(id) {
        CmsCommon.confirm('确认要删除该条登录日志吗？', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/login-logs/' + id).then(function () {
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
            CmsCommon.toast('请先勾选要删除的日志', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 条日志吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/login-logs/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function cleanAll() {
        CmsCommon.confirm('确认要清空全部登录日志吗？该操作不可恢复！', '清空日志').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/login-logs/clean').then(function () {
                CmsCommon.toast('日志已清空', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
