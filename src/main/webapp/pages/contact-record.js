/* =====================================================================
   跟进记录：按客户/时间搜索、分页、新增、删除/批量。
   接口：/api/contact-records、/api/customers/options
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, customerId: '', beginTime: '', endTime: '' };
    var customerOptions = [];

    var CONTACT_TYPE_MAP = {
        1: ['电话沟通', 'badge-primary'],
        2: ['邮件往来', 'badge-info'],
        3: ['上门拜访', 'badge-success'],
        4: ['线上会议', 'badge-warning'],
        5: ['即时通讯', 'badge-gray'],
        6: ['其它方式', 'badge-gray']
    };

    var RESULT_STATUS_MAP = {
        0: ['待跟进', 'badge-warning'],
        1: ['成功', 'badge-success'],
        2: ['失败', 'badge-danger'],
        3: ['暂缓', 'badge-gray']
    };

    function init() {
        bindEvents();
        loadCustomers();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.customerId = document.getElementById('q-customer').value;
            queryState.beginTime = document.getElementById('q-begin').value;
            queryState.endTime = document.getElementById('q-end').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-customer').value = '';
            document.getElementById('q-begin').value = '';
            document.getElementById('q-end').value = '';
            queryState = { pageNum: 1, pageSize: 10, customerId: '', beginTime: '', endTime: '' };
            loadList();
        };
        document.getElementById('btn-add').onclick = function () { openAddModal(); };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-save').onclick = saveRecord;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    /** 加载客户下拉选项 */
    function loadCustomers() {
        CmsRequest.get('/api/customers/options').then(function (result) {
            customerOptions = result.data || [];
            renderCustomerSelect(document.getElementById('q-customer'), '全部客户');
            renderCustomerSelect(document.getElementById('f-customer'), '请选择客户');
        }).catch(function () {
            customerOptions = [];
        });
    }

    function renderCustomerSelect(selectEl, placeholder) {
        var html = '<option value="">' + placeholder + '</option>';
        customerOptions.forEach(function (c) {
            html += '<option value="' + c.id + '">' + escapeHtml(c.customerName || ('客户#' + c.id)) + '</option>';
        });
        selectEl.innerHTML = html;
    }

    function loadList() {
        CmsRequest.get('/api/contact-records', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('record-tbody').innerHTML =
                '<tr><td colspan="11" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function typeBadge(type) {
        var item = CONTACT_TYPE_MAP[type];
        if (!item) {
            return '<span class="badge badge-gray">其它</span>';
        }
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    function resultStatusBadge(status) {
        var item = RESULT_STATUS_MAP[status];
        if (!item) {
            return '<span class="badge badge-gray">-</span>';
        }
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    function renderTable(list) {
        var tbody = document.getElementById('record-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="11" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (r) {
            var resultBadge = resultStatusBadge(r.resultStatus);
            html += '<tr data-id="' + r.id + '" title="' + escapeHtml(r.content || '') + '">'
                + '<td><input type="checkbox" class="row-check" value="' + r.id + '"></td>'
                + '<td>' + r.id + '</td>'
                + '<td>' + escapeHtml(r.customerName || ('客户#' + (r.customerId || '-'))) + '</td>'
                + '<td class="col-wrap" style="max-width:180px;">' + escapeHtml(r.title || '-') + '</td>'
                + '<td>' + typeBadge(r.contactType) + '</td>'
                + '<td>' + escapeHtml(r.contactPerson || '-') + '</td>'
                + '<td>' + escapeHtml(r.contactUserName || '-') + '</td>'
                + '<td>' + escapeHtml(formatDate(r.contactTime)) + '</td>'
                + '<td>' + resultBadge + '</td>'
                + '<td>' + escapeHtml(formatDate(r.nextContactTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-delete').onclick = function () { deleteRecord(id); };
        });
    }

    function openAddModal() {
        ['tip-customer', 'tip-title', 'tip-content'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        document.getElementById('f-customer').value = '';
        document.getElementById('f-title').value = '';
        document.getElementById('f-type').value = 1;
        document.getElementById('f-time').value = '';
        document.getElementById('f-contact-person').value = '';
        document.getElementById('f-contact-phone').value = '';
        document.getElementById('f-location').value = '';
        document.getElementById('f-content').value = '';
        document.getElementById('f-next-plan').value = '';
        document.getElementById('f-next-time').value = '';
        CmsCommon.openModal('record-modal');
    }

    function saveRecord() {
        var customerId = document.getElementById('f-customer').value;
        var title = document.getElementById('f-title').value.trim();
        var content = document.getElementById('f-content').value.trim();
        var contactTime = document.getElementById('f-time').value;
        var ok = true;
        ['tip-customer', 'tip-title', 'tip-content'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        if (!customerId) {
            document.getElementById('tip-customer').textContent = '请选择客户';
            ok = false;
        }
        if (!title) {
            document.getElementById('tip-title').textContent = '跟进标题不能为空';
            ok = false;
        }
        if (!content) {
            document.getElementById('tip-content').textContent = '跟进内容不能为空';
            ok = false;
        }
        if (!ok) {
            return;
        }
        var payload = {
            customerId: parseInt(customerId, 10),
            title: title,
            contactType: parseInt(document.getElementById('f-type').value, 10),
            contactTime: contactTime ? new Date(contactTime).toISOString() : null,
            contactPerson: document.getElementById('f-contact-person').value.trim(),
            contactPhone: document.getElementById('f-contact-phone').value.trim(),
            location: document.getElementById('f-location').value.trim(),
            content: content,
            nextPlan: document.getElementById('f-next-plan').value.trim(),
            nextContactTime: document.getElementById('f-next-time').value
                ? new Date(document.getElementById('f-next-time').value).toISOString() : null
        };
        CmsRequest.post('/api/contact-records', payload).then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('record-modal');
            loadList();
        }).catch(function () {});
    }

    function deleteRecord(id) {
        CmsCommon.confirm('确认要删除该跟进记录吗？', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/contact-records/' + id).then(function () {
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
            CmsCommon.toast('请先勾选要删除的记录', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 条记录吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/contact-records/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
