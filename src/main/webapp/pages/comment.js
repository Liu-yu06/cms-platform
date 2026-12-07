/* =====================================================================
   评论管理：搜索、分页、审核通过/驳回、单条/批量删除。
   接口：/api/comments
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, nickname: '', articleTitle: '', status: '' };
    var currentCommentId = null;

    function init() {
        bindEvents();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.nickname = document.getElementById('q-nickname').value.trim();
            queryState.articleTitle = document.getElementById('q-article').value.trim();
            queryState.status = document.getElementById('q-status').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-nickname').value = '';
            document.getElementById('q-article').value = '';
            document.getElementById('q-status').value = '';
            queryState = { pageNum: 1, pageSize: 10, nickname: '', articleTitle: '', status: '' };
            loadList();
        };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-pass').onclick = batchPass;
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-pass').onclick = function () { auditCurrent(1); };
        document.getElementById('btn-reject').onclick = function () { auditCurrent(2); };
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    function loadList() {
        CmsRequest.get('/api/comments', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('comment-tbody').innerHTML =
                '<tr><td colspan="9" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function renderTable(list) {
        var tbody = document.getElementById('comment-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (c) {
            html += '<tr data-id="' + c.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + c.id + '"></td>'
                + '<td>' + c.id + '</td>'
                + '<td>' + escapeHtml(c.nickname || '-') + '</td>'
                + '<td class="col-wrap comment-content" title="' + escapeHtml(c.content) + '">' + escapeHtml(c.content) + '</td>'
                + '<td class="col-wrap" style="max-width:200px;">' + escapeHtml(c.articleTitle || ('文章#' + (c.articleId || '-'))) + '</td>'
                + '<td>' + (c.likeCount || 0) + '</td>'
                + '<td>' + CmsCommon.renderDict('commentStatus', c.status) + '</td>'
                + '<td>' + escapeHtml(formatDate(c.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-audit">审核</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-audit').onclick = function () { openDetail(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteComment(id); };
        });
    }

    function openDetail(id) {
        CmsRequest.get('/api/comments/' + id).then(function (result) {
            var c = result.data;
            currentCommentId = id;
            document.getElementById('d-nickname').textContent = c.nickname || '-';
            document.getElementById('d-article').textContent = c.articleTitle || ('文章#' + (c.articleId || '-'));
            document.getElementById('d-time').textContent = formatDate(c.createTime);
            document.getElementById('d-content').textContent = c.content || '';
            document.getElementById('d-reason').value = '';
            CmsCommon.openModal('comment-modal');
        }).catch(function () {});
    }

    function auditCurrent(status) {
        if (!currentCommentId) {
            return;
        }
        var reason = document.getElementById('d-reason').value.trim();
        if (status === 2 && !reason) {
            CmsCommon.toast('驳回时请填写驳回原因', 'warning');
            return;
        }
        var payload = { status: status, reason: reason };
        CmsRequest.post('/api/comments/' + currentCommentId + '/audit', payload).then(function () {
            CmsCommon.toast(status === 1 ? '已通过' : '已驳回', 'success');
            CmsCommon.closeModal('comment-modal');
            loadList();
        }).catch(function () {});
    }

    function deleteComment(id) {
        CmsCommon.confirm('确认要删除该评论吗？删除后不可恢复。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/comments/' + id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function batchPass() {
        var ids = getCheckedIds();
        if (ids.length === 0) {
            CmsCommon.toast('请先勾选要通过的评论', 'warning');
            return;
        }
        CmsCommon.confirm('确认要批量通过选中的 ' + ids.length + ' 条评论吗？', '批量通过').then(function (ok) {
            if (!ok) { return; }
            // 逐条调用审核接口（后端批量审核接口未在契约中，循环处理）
            var chain = Promise.resolve();
            ids.forEach(function (id) {
                chain = chain.then(function () {
                    return CmsRequest.post('/api/comments/' + id + '/audit', { status: 1, reason: '' });
                });
            });
            chain.then(function () {
                CmsCommon.toast('批量审核通过完成', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function batchDelete() {
        var ids = getCheckedIds();
        if (ids.length === 0) {
            CmsCommon.toast('请先勾选要删除的评论', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 条评论吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/comments/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function getCheckedIds() {
        var ids = [];
        document.querySelectorAll('.row-check:checked').forEach(function (box) {
            ids.push(parseInt(box.value, 10));
        });
        return ids;
    }

    document.addEventListener('DOMContentLoaded', init);
})();
