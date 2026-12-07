/* =====================================================================
   标签管理：搜索、分页、新增/编辑/删除/批量删除。
   接口：/api/tags
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, tagName: '' };

    function init() {
        bindEvents();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.tagName = document.getElementById('q-name').value.trim();
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-name').value = '';
            queryState = { pageNum: 1, pageSize: 10, tagName: '' };
            loadList();
        };
        document.getElementById('btn-add').onclick = function () { openEditModal(null); };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-save').onclick = saveTag;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
        // 颜色选择器双向同步
        document.getElementById('t-color').oninput = function () {
            document.getElementById('t-color-text').value = this.value;
        };
        document.getElementById('t-color-text').oninput = function () {
            var v = this.value.trim();
            if (/^#[0-9a-fA-F]{6}$/.test(v)) {
                document.getElementById('t-color').value = v;
            }
        };
        // 预设颜色按钮
        document.querySelectorAll('#color-presets .preset').forEach(function (btn) {
            btn.onclick = function () {
                var color = btn.getAttribute('data-color');
                document.getElementById('t-color').value = color;
                document.getElementById('t-color-text').value = color;
            };
        });
    }

    function loadList() {
        CmsRequest.get('/api/tags', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('tag-tbody').innerHTML =
                '<tr><td colspan="8" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function renderTable(list) {
        var tbody = document.getElementById('tag-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (tag) {
            var color = tag.tagColor || '#14b8a6';
            html += '<tr data-id="' + tag.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + tag.id + '"></td>'
                + '<td>' + tag.id + '</td>'
                + '<td><span class="badge badge-primary">' + escapeHtml(tag.tagName) + '</span></td>'
                + '<td><span class="tag-color-swatch" style="background:' + escapeHtml(color) + ';"></span> <span class="text-muted">' + escapeHtml(color) + '</span></td>'
                + '<td>' + (tag.articleCount || 0) + '</td>'
                + '<td>' + escapeHtml(tag.remark || '-') + '</td>'
                + '<td>' + escapeHtml(formatDate(tag.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteTag(id); };
        });
    }

    function openEditModal(id) {
        document.getElementById('tip-name').textContent = '';
        if (!id) {
            document.getElementById('tag-modal-title').textContent = '新增标签';
            document.getElementById('t-id').value = '';
            document.getElementById('t-name').value = '';
            document.getElementById('t-color').value = '#14b8a6';
            document.getElementById('t-color-text').value = '#14b8a6';
            document.getElementById('t-remark').value = '';
            CmsCommon.openModal('tag-modal');
            return;
        }
        CmsRequest.get('/api/tags/' + id).then(function (result) {
            var tag = result.data;
            document.getElementById('tag-modal-title').textContent = '编辑标签';
            document.getElementById('t-id').value = tag.id;
            document.getElementById('t-name').value = tag.tagName || '';
            var color = tag.tagColor || '#14b8a6';
            document.getElementById('t-color').value = /^#[0-9a-fA-F]{6}$/.test(color) ? color : '#14b8a6';
            document.getElementById('t-color-text').value = color;
            document.getElementById('t-remark').value = tag.remark || '';
            CmsCommon.openModal('tag-modal');
        }).catch(function () {});
    }

    function saveTag() {
        var name = document.getElementById('t-name').value.trim();
        if (!name) {
            document.getElementById('tip-name').textContent = '标签名称不能为空';
            return;
        }
        var payload = {
            tagName: name,
            tagColor: document.getElementById('t-color-text').value.trim() || '#14b8a6',
            remark: document.getElementById('t-remark').value.trim()
        };
        var id = document.getElementById('t-id').value;
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/tags', payload);
        } else {
            promise = CmsRequest.post('/api/tags', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('tag-modal');
            loadList();
        }).catch(function () {});
    }

    function deleteTag(id) {
        CmsCommon.confirm('确认要删除该标签吗？删除后文章将不再关联此标签。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/tags/' + id).then(function () {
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
            CmsCommon.toast('请先勾选要删除的标签', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 个标签吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/tags/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
