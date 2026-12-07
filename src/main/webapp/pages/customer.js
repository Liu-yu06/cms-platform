/* =====================================================================
   客户管理：多条件搜索、分页、新增/编辑、分配负责人、状态/等级变更、
   删除/批量、查看跟进记录。
   接口：/api/customers、/api/users/options
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = {
        pageNum: 1, pageSize: 10,
        customerName: '', companyName: '', contactPerson: '', phone: '',
        level: '', status: '', source: ''
    };
    var currentCustomerId = null;

    var SOURCE_MAP = {
        1: '官网注册', 2: '广告投放', 3: '电话咨询',
        4: '线下活动', 5: '客户转介绍', 6: '展会渠道', 7: '其他渠道'
    };

    function init() {
        bindEvents();
        loadStatistics();
        loadList();
    }

    /** 加载客户统计概览卡片 */
    function loadStatistics() {
        CmsRequest.get('/api/customers/statistics').then(function (result) {
            var data = result.data || {};
            document.getElementById('stat-cust-total').textContent = data.totalCount != null ? data.totalCount : 0;
            document.getElementById('stat-cust-potential').textContent = data.potentialCount != null ? data.potentialCount : 0;
            document.getElementById('stat-cust-deal').textContent = data.dealCount != null ? data.dealCount : 0;
            var amount = data.totalAmount != null ? Number(data.totalAmount).toFixed(2) : '0.00';
            document.getElementById('stat-cust-amount').textContent = '￥' + amount;
        }).catch(function () {
            // 统计接口失败不阻断列表
        });
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.customerName = document.getElementById('q-name').value.trim();
            queryState.companyName = document.getElementById('q-company').value.trim();
            queryState.contactPerson = document.getElementById('q-contact').value.trim();
            queryState.phone = document.getElementById('q-phone').value.trim();
            queryState.level = document.getElementById('q-level').value;
            queryState.status = document.getElementById('q-status').value;
            queryState.source = document.getElementById('q-source').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            ['q-name', 'q-company', 'q-contact', 'q-phone'].forEach(function (id) {
                document.getElementById(id).value = '';
            });
            ['q-level', 'q-status', 'q-source'].forEach(function (id) {
                document.getElementById(id).value = '';
            });
            queryState = {
                pageNum: 1, pageSize: 10,
                customerName: '', companyName: '', contactPerson: '', phone: '',
                level: '', status: '', source: ''
            };
            loadList();
        };
        document.getElementById('btn-add').onclick = function () { openEditModal(null); };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) { box.checked = checked; });
        };
        document.getElementById('btn-batch-delete').onclick = batchDelete;
        document.getElementById('btn-export').onclick = exportCsv;
        document.getElementById('btn-save').onclick = saveCustomer;
        document.getElementById('btn-save-owner').onclick = saveOwner;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    /** 当前页数据缓存，用于导出 */
    var currentList = [];

    function loadList() {
        CmsRequest.get('/api/customers', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            currentList = page.list || [];
            renderTable(currentList);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('customer-tbody').innerHTML =
                '<tr><td colspan="13" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    /** 导出当前页客户为 CSV */
    function exportCsv() {
        if (currentList.length === 0) {
            CmsCommon.toast('当前没有可导出的数据', 'warning');
            return;
        }
        var header = ['ID', '客户名称', '客户编号', '公司', '联系人', '手机号', '等级', '状态', '负责人', '成交金额', '创建时间'];
        var rows = [header.join(',')];
        currentList.forEach(function (c) {
            rows.push([
                c.id,
                '"' + (c.customerName || '').replace(/"/g, '""') + '"',
                '"' + (c.customerCode || '').replace(/"/g, '""') + '"',
                '"' + (c.companyName || '').replace(/"/g, '""') + '"',
                '"' + (c.contactPerson || '').replace(/"/g, '""') + '"',
                c.phone || '',
                customerLevelText(c.level),
                customerStatusText(c.status),
                c.ownerUserName || '',
                c.dealAmount != null ? Number(c.dealAmount).toFixed(2) : '0.00',
                formatDate(c.createTime)
            ].join(','));
        });
        var blob = new Blob(['﻿' + rows.join('\n')], { type: 'text/csv;charset=utf-8;' });
        var url = URL.createObjectURL(blob);
        var link = document.createElement('a');
        link.href = url;
        link.download = 'customers-' + Date.now() + '.csv';
        document.body.appendChild(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(url);
        CmsCommon.toast('导出成功', 'success');
    }

    function customerLevelText(level) {
        var map = { 1: '普通', 2: '银卡', 3: '金卡', 4: '铂金', 5: '钻石' };
        return map[level] || '未知';
    }

    function customerStatusText(status) {
        var map = { 1: '潜在', 2: '意向', 3: '成交', 4: '流失' };
        return map[status] || '未知';
    }

    function renderTable(list) {
        var tbody = document.getElementById('customer-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="13" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (c) {
            var amount = c.dealAmount != null ? Number(c.dealAmount).toFixed(2) : '0.00';
            html += '<tr data-id="' + c.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + c.id + '"></td>'
                + '<td>' + c.id + '</td>'
                + '<td>' + escapeHtml(c.customerName) + '</td>'
                + '<td>' + escapeHtml(c.customerCode || '-') + '</td>'
                + '<td class="col-wrap" style="max-width:160px;">' + escapeHtml(c.companyName || '-') + '</td>'
                + '<td>' + escapeHtml(c.contactPerson || '-') + '</td>'
                + '<td>' + escapeHtml(c.phone || '-') + '</td>'
                + '<td>' + CmsCommon.renderDict('customerLevel', c.level) + '</td>'
                + '<td>' + CmsCommon.renderDict('customerStatus', c.status) + '</td>'
                + '<td>' + escapeHtml(c.ownerUserName || '-') + '</td>'
                + '<td>￥' + escapeHtml(amount) + '</td>'
                + '<td>' + escapeHtml(formatDate(c.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-owner">分配负责人</button>'
                + '<button class="btn-link btn-status">改状态</button>'
                + '<button class="btn-link btn-level">改等级</button>'
                + '<button class="btn-link btn-follow">跟进记录</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(id); };
            tr.querySelector('.btn-owner').onclick = function () { openOwnerModal(id); };
            tr.querySelector('.btn-status').onclick = function () { changeStatus(id); };
            tr.querySelector('.btn-level').onclick = function () { changeLevel(id); };
            tr.querySelector('.btn-follow').onclick = function () { openFollowModal(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteCustomer(id); };
        });
    }

    function openEditModal(id) {
        ['tip-name', 'tip-phone', 'tip-email'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        if (!id) {
            document.getElementById('customer-modal-title').textContent = '新增客户';
            document.getElementById('cu-id').value = '';
            ['cu-name', 'cu-code', 'cu-company', 'cu-contact', 'cu-phone', 'cu-email',
             'cu-industry', 'cu-website', 'cu-region', 'cu-address', 'cu-remark'].forEach(function (fid) {
                document.getElementById(fid).value = '';
            });
            document.getElementById('cu-gender').value = 0;
            document.getElementById('cu-level').value = 1;
            document.getElementById('cu-source').value = 1;
            document.getElementById('cu-next').value = '';
            CmsCommon.openModal('customer-modal');
            return;
        }
        CmsRequest.get('/api/customers/' + id).then(function (result) {
            var c = result.data;
            document.getElementById('customer-modal-title').textContent = '编辑客户';
            document.getElementById('cu-id').value = c.id;
            document.getElementById('cu-name').value = c.customerName || '';
            document.getElementById('cu-code').value = c.customerCode || '';
            document.getElementById('cu-company').value = c.companyName || '';
            document.getElementById('cu-contact').value = c.contactPerson || '';
            document.getElementById('cu-phone').value = c.phone || '';
            document.getElementById('cu-email').value = c.email || '';
            document.getElementById('cu-gender').value = c.gender == null ? 0 : c.gender;
            document.getElementById('cu-level').value = c.level || 1;
            document.getElementById('cu-source').value = c.source || 1;
            document.getElementById('cu-industry').value = c.industry || '';
            document.getElementById('cu-website').value = c.website || '';
            document.getElementById('cu-region').value = c.region || '';
            document.getElementById('cu-address').value = c.address || '';
            document.getElementById('cu-next').value = c.nextContactTime ? formatDate(c.nextContactTime, 'yyyy-MM-dd') : '';
            document.getElementById('cu-remark').value = c.remark || '';
            CmsCommon.openModal('customer-modal');
        }).catch(function () {});
    }

    function validate() {
        var name = document.getElementById('cu-name').value.trim();
        var phone = document.getElementById('cu-phone').value.trim();
        var email = document.getElementById('cu-email').value.trim();
        var ok = true;
        ['tip-name', 'tip-phone', 'tip-email'].forEach(function (tip) {
            document.getElementById(tip).textContent = '';
        });
        if (!name) {
            document.getElementById('tip-name').textContent = '客户名称不能为空';
            ok = false;
        }
        if (phone && !/^1[3-9]\d{9}$/.test(phone) && !/^0\d{2,3}-?\d{7,8}$/.test(phone)) {
            document.getElementById('tip-phone').textContent = '联系电话格式不正确';
            ok = false;
        }
        if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            document.getElementById('tip-email').textContent = '邮箱格式不正确';
            ok = false;
        }
        return ok;
    }

    function saveCustomer() {
        if (!validate()) { return; }
        var payload = {
            customerName: document.getElementById('cu-name').value.trim(),
            customerCode: document.getElementById('cu-code').value.trim(),
            companyName: document.getElementById('cu-company').value.trim(),
            contactPerson: document.getElementById('cu-contact').value.trim(),
            phone: document.getElementById('cu-phone').value.trim(),
            email: document.getElementById('cu-email').value.trim(),
            gender: parseInt(document.getElementById('cu-gender').value, 10),
            level: parseInt(document.getElementById('cu-level').value, 10),
            source: parseInt(document.getElementById('cu-source').value, 10),
            industry: document.getElementById('cu-industry').value.trim(),
            website: document.getElementById('cu-website').value.trim(),
            region: document.getElementById('cu-region').value.trim(),
            address: document.getElementById('cu-address').value.trim(),
            remark: document.getElementById('cu-remark').value.trim(),
            nextContactTime: document.getElementById('cu-next').value || null
        };
        var id = document.getElementById('cu-id').value;
        var promise;
        if (id) {
            payload.id = parseInt(id, 10);
            promise = CmsRequest.put('/api/customers', payload);
        } else {
            promise = CmsRequest.post('/api/customers', payload);
        }
        promise.then(function () {
            CmsCommon.toast('保存成功', 'success');
            CmsCommon.closeModal('customer-modal');
            loadList();
        }).catch(function () {});
    }

    function openOwnerModal(id) {
        currentCustomerId = id;
        CmsRequest.get('/api/customers/' + id).then(function (result) {
            var c = result.data;
            document.getElementById('owner-customer-name').textContent = c.customerName || '';
            return CmsRequest.get('/api/users/options').then(function (uResult) {
                var users = uResult.data || [];
                var html = '<option value="">暂不分配</option>';
                users.forEach(function (u) {
                    var selected = c.ownerUserId === u.id ? 'selected' : '';
                    html += '<option value="' + u.id + '" ' + selected + '>'
                        + escapeHtml(u.nickname || u.username || ('用户#' + u.id)) + '</option>';
                });
                document.getElementById('owner-user').innerHTML = html;
                CmsCommon.openModal('owner-modal');
            });
        }).catch(function () {});
    }

    function saveOwner() {
        if (!currentCustomerId) { return; }
        var ownerUserId = document.getElementById('owner-user').value;
        CmsRequest.post('/api/customers/' + currentCustomerId + '/owner', {
            ownerUserId: ownerUserId ? parseInt(ownerUserId, 10) : null
        }).then(function () {
            CmsCommon.toast('分配成功', 'success');
            CmsCommon.closeModal('owner-modal');
            loadList();
        }).catch(function () {});
    }

    function changeStatus(id) {
        var next = prompt('请输入新状态（1=潜在客户 2=意向客户 3=成交客户 4=流失客户）：', '2');
        if (next === null) { return; }
        next = parseInt(next, 10);
        if ([1, 2, 3, 4].indexOf(next) === -1) {
            CmsCommon.toast('状态取值非法', 'warning');
            return;
        }
        CmsRequest.put('/api/customers/' + id + '/status', { status: next }).then(function () {
            CmsCommon.toast('状态更新成功', 'success');
            loadList();
        }).catch(function () {});
    }

    function changeLevel(id) {
        var next = prompt('请输入新等级（1=普通 2=银卡 3=金卡 4=铂金 5=钻石）：', '2');
        if (next === null) { return; }
        next = parseInt(next, 10);
        if (next < 1 || next > 5) {
            CmsCommon.toast('等级取值范围为 1-5', 'warning');
            return;
        }
        CmsRequest.put('/api/customers/' + id + '/level', { level: next }).then(function () {
            CmsCommon.toast('等级更新成功', 'success');
            loadList();
        }).catch(function () {});
    }

    function openFollowModal(id) {
        CmsRequest.get('/api/customers/' + id).then(function (result) {
            var c = result.data;
            document.getElementById('follow-customer-name').textContent = c.customerName || '';
            return CmsRequest.get('/api/contact-records', { customerId: id, pageNum: 1, pageSize: 50 });
        }).then(function (recResult) {
            var list = (recResult && recResult.data && recResult.data.list) || [];
            var box = document.getElementById('follow-list');
            if (list.length === 0) {
                box.innerHTML = '<p class="text-muted">暂无跟进记录</p>';
            } else {
                box.innerHTML = list.map(function (r) {
                    return '<div class="follow-item">'
                        + '<div class="flex-between">'
                        + '<strong>' + escapeHtml(r.title || '跟进记录') + '</strong>'
                        + '<span class="text-muted">' + escapeHtml(formatDate(r.contactTime)) + '</span>'
                        + '</div>'
                        + '<div class="text-muted mt-8" style="font-size:12px;">方式：' + escapeHtml(contactTypeText(r.contactType))
                        + ' ｜ 跟进人：' + escapeHtml(r.contactUserName || '-') + '</div>'
                        + '<div class="mt-8">' + escapeHtml(r.content || '') + '</div>'
                        + (r.nextPlan ? '<div class="text-muted mt-8" style="font-size:12px;">下次计划：' + escapeHtml(r.nextPlan) + '</div>' : '')
                        + '</div>';
                }).join('');
            }
            CmsCommon.openModal('follow-modal');
        }).catch(function () {
            CmsCommon.toast('加载跟进记录失败', 'error');
        });
    }

    function contactTypeText(type) {
        var map = { 1: '电话沟通', 2: '邮件往来', 3: '上门拜访', 4: '线上会议', 5: '即时通讯', 6: '其它' };
        return map[type] || '其它';
    }

    function deleteCustomer(id) {
        CmsCommon.confirm('确认要删除该客户吗？其跟进记录将一并删除。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/customers/' + id).then(function () {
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
            CmsCommon.toast('请先勾选要删除的客户', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 个客户吗？', '批量删除').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/customers/batch', { ids: ids.join(',') }).then(function () {
                CmsCommon.toast('批量删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    document.addEventListener('DOMContentLoaded', init);
})();
