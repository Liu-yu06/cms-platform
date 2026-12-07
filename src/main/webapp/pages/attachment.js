/* =====================================================================
   附件管理：搜索、分页、上传、下载、删除。
   接口：/api/attachments、/api/attachments/upload
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    var queryState = { pageNum: 1, pageSize: 10, fileName: '', fileType: '' };

    var FILE_TYPE_MAP = {
        1: ['图片', 'badge-success'],
        2: ['文档', 'badge-primary'],
        3: ['视频', 'badge-warning'],
        4: ['音频', 'badge-info'],
        5: ['压缩包', 'badge-gray'],
        6: ['其它', 'badge-gray']
    };

    function init() {
        bindEvents();
        loadList();
        loadStats();
    }

    /** 加载附件统计概览（基于列表接口聚合，避免新增后端接口） */
    function loadStats() {
        CmsRequest.get('/api/attachments', { pageNum: 1, pageSize: 1 }).then(function (result) {
            var total = (result.data && result.data.total) || 0;
            document.getElementById('stat-total').textContent = total;
        }).catch(function () {});
        // 拉取较大页做类型聚合
        CmsRequest.get('/api/attachments', { pageNum: 1, pageSize: 500 }).then(function (result) {
            var list = (result.data && result.data.list) || [];
            var image = 0, doc = 0, totalSize = 0;
            list.forEach(function (a) {
                if (a.fileType === 1) { image++; }
                if (a.fileType === 2) { doc++; }
                totalSize += Number(a.fileSize || 0);
            });
            document.getElementById('stat-image').textContent = image;
            document.getElementById('stat-doc').textContent = doc;
            document.getElementById('stat-size').textContent = formatSize(totalSize);
        }).catch(function () {});
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.fileName = document.getElementById('q-name').value.trim();
            queryState.fileType = document.getElementById('q-type').value;
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-name').value = '';
            document.getElementById('q-type').value = '';
            queryState = { pageNum: 1, pageSize: 10, fileName: '', fileType: '' };
            loadList();
        };
        document.getElementById('btn-upload').onclick = function () {
            document.getElementById('f-file').value = '';
            document.getElementById('f-article-id').value = '';
            document.getElementById('tip-file').textContent = '';
            CmsCommon.openModal('upload-modal');
        };
        document.getElementById('btn-confirm-upload').onclick = doUpload;
        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () { CmsCommon.closeModal(el.getAttribute('data-close')); };
        });
    }

    function loadList() {
        CmsRequest.get('/api/attachments', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            renderTable(page.list || []);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('attachment-tbody').innerHTML =
                '<tr><td colspan="10" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    function renderTypeBadge(type) {
        var item = FILE_TYPE_MAP[type];
        if (!item) {
            return '<span class="badge badge-gray">未知</span>';
        }
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    function formatSize(bytes) {
        if (!bytes && bytes !== 0) {
            return '-';
        }
        var b = Number(bytes);
        if (b < 1024) {
            return b + ' B';
        }
        if (b < 1024 * 1024) {
            return (b / 1024).toFixed(1) + ' KB';
        }
        if (b < 1024 * 1024 * 1024) {
            return (b / 1024 / 1024).toFixed(1) + ' MB';
        }
        return (b / 1024 / 1024 / 1024).toFixed(2) + ' GB';
    }

    function renderTable(list) {
        var tbody = document.getElementById('attachment-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="10" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (a) {
            var ext = (a.fileExt || '').replace(/^\./, '').toUpperCase();
            var iconText = ext ? ext.substring(0, 4) : 'FILE';
            html += '<tr data-id="' + a.id + '">'
                + '<td>' + a.id + '</td>'
                + '<td class="col-wrap" style="max-width:260px;"><span class="file-icon">' + escapeHtml(iconText) + '</span><span title="' + escapeHtml(a.fileName) + '">' + escapeHtml(a.fileName) + '</span></td>'
                + '<td>' + renderTypeBadge(a.fileType) + '</td>'
                + '<td>' + escapeHtml(a.fileExt || '-') + '</td>'
                + '<td>' + escapeHtml(formatSize(a.fileSize)) + '</td>'
                + '<td>' + escapeHtml(a.articleTitle || (a.articleId ? ('文章#' + a.articleId) : '-')) + '</td>'
                + '<td>' + (a.downloadCount || 0) + '</td>'
                + '<td>' + escapeHtml(a.uploadUserName || '-') + '</td>'
                + '<td>' + escapeHtml(formatDate(a.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-download">下载</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;
        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-download').onclick = function () { downloadFile(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteFile(id); };
        });
    }

    function downloadFile(id) {
        CmsRequest.download('/api/attachments/' + id + '/download').then(function (blob) {
            var url = URL.createObjectURL(blob);
            var a = document.createElement('a');
            a.href = url;
            // 从响应头拿不到文件名时，用 id 兜底
            a.download = 'attachment-' + id;
            document.body.appendChild(a);
            a.click();
            a.remove();
            URL.revokeObjectURL(url);
            CmsCommon.toast('下载已开始', 'success');
            loadList();
        }).catch(function () {
            CmsCommon.toast('下载失败', 'error');
        });
    }

    function deleteFile(id) {
        CmsCommon.confirm('确认要删除该附件吗？删除后前台将无法访问。', '删除确认').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.del('/api/attachments/' + id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    function doUpload() {
        var fileInput = document.getElementById('f-file');
        var file = fileInput.files && fileInput.files[0];
        if (!file) {
            document.getElementById('tip-file').textContent = '请选择要上传的文件';
            return;
        }
        var formData = new FormData();
        formData.append('file', file);
        var articleId = document.getElementById('f-article-id').value.trim();
        if (articleId) {
            formData.append('articleId', articleId);
        }
        CmsRequest.upload('/api/attachments/upload', formData).then(function () {
            CmsCommon.toast('上传成功', 'success');
            CmsCommon.closeModal('upload-modal');
            loadList();
        }).catch(function () {});
    }

    document.addEventListener('DOMContentLoaded', init);
})();
