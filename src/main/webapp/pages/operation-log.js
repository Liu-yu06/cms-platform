/* =====================================================================
   操作日志：多条件搜索、分页、详情查看、删除/批量删除/清空。
   接口：/api/operation-logs
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, operUserName: '', title: '', businessType: '', beginTime: '', endTime: '' };
    /** 当前页数据缓存，用于详情弹窗展示 */
    var currentList = [];

    var BIZ_TYPE_MAP = {
        0: ['其它', 'badge-gray'],
        1: ['新增', 'badge-success'],
        2: ['修改', 'badge-primary'],
        3: ['删除', 'badge-danger'],
        4: ['查询', 'badge-info'],
        5: ['导出', 'badge-warning'],
        6: ['审核', 'badge-warning'],
        7: ['登录', 'badge-success'],
        8: ['退出', 'badge-gray'],
        9: ['授权', 'badge-primary']
    };

    function init() {
        bindEvents();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.operUserName = document.getElementById('q-user').value.trim();
            queryState.title = document.getElementById('q-title').value.trim();
            queryState.businessType = document.getElementById('q-type').value;
            queryState.beginTime = document.getElementById('q-begin').value;
            queryState.endTime = document.getElementById('q-end').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-user').value = '';
            document.getElementById('q-title').value = '';
            document.getElementById('q-type').value = '';
            document.getElementById('q-begin').value = '';
            document.getElementById('q-end').value = '';
            queryState = { pageNum: 1, pageSize: 10, operUserName: '', title: '', businessType: '', beginTime: '', endTime: '' };
            loadList();
        };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-clean').onclick = cleanAll;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    function bizBadge(type) {
        var item = BIZ_TYPE_MAP[type];
        if (!item) {
            return '<span class="badge badge-gray">未知</span>';
        }
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    function loadList() {
        CmsRequest.get('/api/operation-logs', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            currentList = page.list || [];
            renderTable(currentList);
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
            html += '<tr data-id="' + log.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + log.id + '"></td>'
                + '<td>' + log.id + '</td>'
                + '<td>' + escapeHtml(log.title || '-') + '</td>'
                + '<td>' + bizBadge(log.businessType) + '</td>'
                + '<td><span class="badge badge-gray">' + escapeHtml(log.requestMethod || '-') + '</span></td>'
                + '<td class="col-wrap" style="max-width:220px;">' + escapeHtml(log.requestUrl || '-') + '</td>'
                + '<td>' + escapeHtml(log.operUserName || '-') + '</td>'
                + '<td>' + escapeHtml(log.operIp || '-') + '</td>'
                + '<td>' + (log.costTime || 0) + '</td>'
                + '<td>' + escapeHtml(formatDate(log.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-detail">详情</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-detail').onclick = function () { showDetail(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteOne(id); };
        });
    }

    /** 日志详情：从当前页缓存中读取对应记录并填充弹窗 */
    function showDetail(id) {
        var log = null;
        for (var i = 0; i < currentList.length; i++) {
            if (currentList[i].id === id) {
                log = currentList[i];
                break;
            }
        }
        if (!log) {
            CmsCommon.toast('未找到该日志记录', 'warning');
            return;
        }
        document.getElementById('d-title').textContent = log.title || '-';
        document.getElementById('d-type').innerHTML = bizBadge(log.businessType);
        document.getElementById('d-method').textContent = log.method || '-';
        document.getElementById('d-url').textContent = log.requestMethod
            ? (log.requestMethod + ' ' + (log.requestUrl || '')) : (log.requestUrl || '-');
        document.getElementById('d-param').textContent = log.requestParam || '-';
        document.getElementById('d-result').textContent = log.responseResult || '-';
        document.getElementById('d-error').textContent = log.errorMsg || '无';
        document.getElementById('d-user').textContent =
            (log.operUserName || '-') + (log.operUserId ? '（ID:' + log.operUserId + '）' : '');
        document.getElementById('d-ip').textContent = log.operIp || '-';
        document.getElementById('d-cost').textContent = (log.costTime || 0) + ' ms';
        document.getElementById('d-time').textContent = formatDate(log.createTime);
        CmsCommon.openModal('log-modal');
    }

    function deleteOne(id) {
        CmsCommon.confirm('确认要删除该条日志吗？', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/operation-logs/' + id).then(function () {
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
            CmsRequest.del('/api/operation-logs/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function cleanAll() {
        CmsCommon.confirm('确认要清空全部操作日志吗？该操作不可恢复！', '清空日志').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/operation-logs/clean').then(function () {
                CmsCommon.toast('日志已清空', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
