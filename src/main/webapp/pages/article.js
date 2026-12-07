/* =====================================================================
   文章管理：多条件搜索、分页、新增/编辑、提交审核、批量发布/下架、
   批量删除、单条删除、审核弹窗。
   接口：/api/articles、/api/categories/tree、/api/tags
   ===================================================================== */
(function () {
    'use strict';

    var CmsRequest = window.CmsRequest;
    var CmsCommon = window.CmsCommon;
    var escapeHtml = CmsCommon.escapeHtml;
    var formatDate = CmsCommon.formatDate;

    /** 当前查询状态 */
    var queryState = {
        pageNum: 1,
        pageSize: 10,
        title: '',
        authorName: '',
        categoryId: '',
        status: '',
        tagId: '',
        isRecommend: '',
        beginTime: '',
        endTime: ''
    };

    /** 分类树扁平化后的选项列表 */
    var categoryOptions = [];
    /** 全部标签 */
    var tagList = [];

    /* ---------------- 初始化 ---------------- */
    function init() {
        bindEvents();
        loadCategories();
        loadTags();
        loadList();
    }

    function bindEvents() {
        document.getElementById('btn-search').onclick = function () {
            queryState.title = document.getElementById('q-title').value.trim();
            queryState.authorName = document.getElementById('q-author').value.trim();
            queryState.categoryId = document.getElementById('q-category').value;
            queryState.status = document.getElementById('q-status').value;
            queryState.tagId = document.getElementById('q-tag').value;
            queryState.isRecommend = document.getElementById('q-recommend').value;
            queryState.beginTime = document.getElementById('q-begin').value;
            queryState.endTime = document.getElementById('q-end').value;
            queryState.pageSize = parseInt(document.getElementById('q-page-size').value, 10);
            queryState.pageNum = 1;
            loadList();
        };
        document.getElementById('btn-reset').onclick = function () {
            document.getElementById('q-title').value = '';
            document.getElementById('q-author').value = '';
            document.getElementById('q-category').value = '';
            document.getElementById('q-status').value = '';
            document.getElementById('q-tag').value = '';
            document.getElementById('q-recommend').value = '';
            document.getElementById('q-begin').value = '';
            document.getElementById('q-end').value = '';
            queryState = { pageNum: 1, pageSize: 10, title: '', authorName: '', categoryId: '', status: '', tagId: '', isRecommend: '', beginTime: '', endTime: '' };
            loadList();
        };

        document.getElementById('btn-add').onclick = function () {
            openEditModal(null);
        };
        document.getElementById('check-all').onchange = function () {
            var checked = this.checked;
            document.querySelectorAll('.row-check').forEach(function (box) {
                box.checked = checked;
            });
            updateSelectedCount();
        };
        // 行勾选时更新已选数量提示
        document.getElementById('article-tbody').addEventListener('change', function (e) {
            if (e.target.classList.contains('row-check')) {
                updateSelectedCount();
            }
        });
        document.getElementById('btn-batch-publish').onclick = function () {
            batchOperate('/api/articles/batch-publish', '确认要批量发布选中的文章吗？');
        };
        document.getElementById('btn-batch-offline').onclick = function () {
            batchOperate('/api/articles/batch-offline', '确认要批量下架选中的文章吗？下架后前台将不再展示。');
        };
        document.getElementById('btn-batch-delete').onclick = function () {
            batchDelete();
        };
        document.getElementById('btn-export').onclick = function () {
            exportCsv();
        };

        document.getElementById('btn-save').onclick = function () {
            saveArticle(false);
        };
        document.getElementById('btn-save-submit').onclick = function () {
            saveArticle(true);
        };
        document.getElementById('btn-audit-confirm').onclick = confirmAudit;

        document.querySelectorAll('[data-close]').forEach(function (el) {
            el.onclick = function () {
                CmsCommon.closeModal(el.getAttribute('data-close'));
            };
        });

        document.getElementById('f-cover').oninput = function () {
            previewCover(this.value);
        };
    }

    /** 加载分类树，扁平化为下拉选项 */
    function loadCategories() {
        CmsRequest.get('/api/categories/tree').then(function (result) {
            var tree = result.data || [];
            categoryOptions = [];
            flattenTree(tree, 0);
            renderCategorySelect(document.getElementById('q-category'), '全部分类');
            renderCategorySelect(document.getElementById('f-category'), '请选择分类');
        }).catch(function () {
            // 分类加载失败不阻断列表
        });
    }

    function flattenTree(nodes, depth) {
        if (!nodes) {
            return;
        }
        nodes.forEach(function (node) {
            categoryOptions.push({ id: node.id, name: new Array(depth + 1).join('　') + (node.categoryName || node.name || '-') });
            if (node.children && node.children.length) {
                flattenTree(node.children, depth + 1);
            }
        });
    }

    function renderCategorySelect(selectEl, placeholder) {
        var html = '<option value="">' + placeholder + '</option>';
        categoryOptions.forEach(function (item) {
            html += '<option value="' + item.id + '">' + escapeHtml(item.name) + '</option>';
        });
        selectEl.innerHTML = html;
    }

    /** 加载标签列表（分页取前 200 个用于筛选与多选） */
    function loadTags() {
        CmsRequest.get('/api/tags', { pageNum: 1, pageSize: 200 }).then(function (result) {
            tagList = (result.data && result.data.list) || [];
            var qTag = document.getElementById('q-tag');
            var qHtml = '<option value="">全部标签</option>';
            tagList.forEach(function (tag) {
                qHtml += '<option value="' + tag.id + '">' + escapeHtml(tag.tagName) + '</option>';
            });
            qTag.innerHTML = qHtml;

            var box = document.getElementById('f-tags');
            if (tagList.length === 0) {
                box.innerHTML = '<span class="text-muted" style="font-size:12px;">暂无可选标签</span>';
                return;
            }
            box.innerHTML = tagList.map(function (tag) {
                return '<label><input type="checkbox" name="f-tag" value="' + tag.id + '">'
                    + escapeHtml(tag.tagName) + '</label>';
            }).join('');
        }).catch(function () {
            tagList = [];
        });
    }

    /** 当前页数据缓存，用于导出 CSV */
    var currentList = [];

    /** 加载文章列表 */
    function loadList() {
        CmsRequest.get('/api/articles', queryState).then(function (result) {
            var page = result.data || { list: [], total: 0, pageNum: 1, pages: 0 };
            currentList = page.list || [];
            renderTable(currentList);
            CmsCommon.renderPagination('pagination', page, function (target) {
                queryState.pageNum = target;
                loadList();
            });
        }).catch(function () {
            document.getElementById('article-tbody').innerHTML =
                '<tr><td colspan="11" class="text-center text-danger">加载失败</td></tr>';
        });
    }

    /** 导出当前筛选结果为 CSV（仅当前页） */
    function exportCsv() {
        if (currentList.length === 0) {
            CmsCommon.toast('当前没有可导出的数据', 'warning');
            return;
        }
        var header = ['ID', '标题', '分类', '作者', '状态', '浏览量', '评论数', '发布时间'];
        var rows = [header.join(',')];
        currentList.forEach(function (a) {
            var row = [
                a.id,
                '"' + (a.title || '').replace(/"/g, '""') + '"',
                '"' + (a.categoryName || '').replace(/"/g, '""') + '"',
                '"' + (a.authorName || '').replace(/"/g, '""') + '"',
                articleStatusText(a.status),
                a.viewCount || 0,
                a.commentCount || 0,
                formatDate(a.publishTime || a.createTime)
            ];
            rows.push(row.join(','));
        });
        var blob = new Blob(['﻿' + rows.join('\n')], { type: 'text/csv;charset=utf-8;' });
        var url = URL.createObjectURL(blob);
        var link = document.createElement('a');
        link.href = url;
        link.download = 'articles-' + Date.now() + '.csv';
        document.body.appendChild(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(url);
        CmsCommon.toast('导出成功', 'success');
    }

    /** 文章状态码转文字 */
    function articleStatusText(status) {
        var map = { 0: '草稿', 1: '待审核', 2: '已发布', 3: '审核驳回', 4: '已下架' };
        return map[status] || '未知';
    }

    /** 渲染表格 */
    function renderTable(list) {
        var tbody = document.getElementById('article-tbody');
        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="11" class="text-center text-muted">暂无数据</td></tr>';
            return;
        }
        var html = '';
        list.forEach(function (article) {
            var tagHtml = '';
            if (article.tags && article.tags.length) {
                tagHtml = article.tags.map(function (t) {
                    return '<span class="badge badge-info">' + escapeHtml(t.tagName || t.name || '') + '</span>';
                }).join(' ');
            } else {
                tagHtml = '<span class="text-muted">-</span>';
            }
            html += '<tr data-id="' + article.id + '">'
                + '<td><input type="checkbox" class="row-check" value="' + article.id + '"></td>'
                + '<td>' + article.id + '</td>'
                + '<td class="col-wrap col-summary" title="' + escapeHtml(article.title) + '">' + escapeHtml(article.title) + '</td>'
                + '<td>' + escapeHtml(article.categoryName || '-') + '</td>'
                + '<td>' + escapeHtml(article.authorName || '-') + '</td>'
                + '<td>' + tagHtml + '</td>'
                + '<td>' + CmsCommon.renderDict('articleStatus', article.status) + '</td>'
                + '<td>' + (article.viewCount || 0) + '</td>'
                + '<td>' + (article.commentCount || 0) + '</td>'
                + '<td>' + escapeHtml(formatDate(article.publishTime || article.createTime)) + '</td>'
                + '<td class="col-actions">'
                + '<button class="btn-link btn-view">查看</button>'
                + '<button class="btn-link btn-edit">编辑</button>'
                + '<button class="btn-link btn-top">' + (article.isTop ? '取消置顶' : '置顶') + '</button>'
                + '<button class="btn-link btn-submit">送审</button>'
                + '<button class="btn-link btn-audit">审核</button>'
                + '<button class="btn-link btn-delete danger">删除</button>'
                + '</td>'
                + '</tr>';
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('tr[data-id]').forEach(function (tr) {
            var id = parseInt(tr.getAttribute('data-id'), 10);
            tr.querySelector('.btn-view').onclick = function () { viewArticle(id); };
            tr.querySelector('.btn-edit').onclick = function () { openEditModal(id); };
            tr.querySelector('.btn-top').onclick = function () { toggleTop(id); };
            tr.querySelector('.btn-submit').onclick = function () { submitForAudit(id); };
            tr.querySelector('.btn-audit').onclick = function () { openAuditModal(id); };
            tr.querySelector('.btn-delete').onclick = function () { deleteArticle(id); };
        });
    }

    /** 查看文章详情 */
    function viewArticle(id) {
        CmsRequest.get('/api/articles/' + id).then(function (result) {
            var a = result.data;
            document.getElementById('v-title').textContent = a.title || '-';
            var meta = '作者：' + escapeHtml(a.authorName || '-')
                + ' ｜ 分类：' + escapeHtml(a.categoryName || '-')
                + ' ｜ 浏览：' + (a.viewCount || 0)
                + ' ｜ 评论：' + (a.commentCount || 0)
                + ' ｜ 发布时间：' + escapeHtml(formatDate(a.publishTime || a.createTime));
            document.getElementById('v-meta').innerHTML = meta;
            document.getElementById('v-summary').textContent = a.summary ? ('摘要：' + a.summary) : '暂无摘要';
            document.getElementById('v-content').textContent = a.content || '（暂无正文内容）';
            CmsCommon.openModal('view-modal');
        }).catch(function () {});
    }

    /** 打开新增/编辑弹窗 */
    function openEditModal(id) {
        CmsCommon.resetForm(document.getElementById('article-form'));
        document.getElementById('tip-title').textContent = '';
        document.getElementById('tip-category').textContent = '';
        document.getElementById('f-cover-preview').style.display = 'none';

        if (!id) {
            document.getElementById('article-modal-title').textContent = '新增文章';
            document.getElementById('f-id').value = '';
            document.getElementById('f-type').value = '1';
            document.getElementById('f-recommend').value = '0';
            document.getElementById('f-sort').value = '0';
            CmsCommon.openModal('article-modal');
            return;
        }

        CmsRequest.get('/api/articles/' + id).then(function (result) {
            var article = result.data;
            document.getElementById('article-modal-title').textContent = '编辑文章';
            document.getElementById('f-id').value = article.id;
            document.getElementById('f-title').value = article.title || '';
            document.getElementById('f-category').value = article.categoryId || '';
            document.getElementById('f-type').value = article.articleType || 1;
            document.getElementById('f-summary').value = article.summary || '';
            document.getElementById('f-content').value = article.content || '';
            document.getElementById('f-cover').value = article.coverImage || '';
            document.getElementById('f-source').value = article.source || '';
            document.getElementById('f-sort').value = article.sortNo || 0;
            document.getElementById('f-recommend').value = article.isRecommend || 0;
            previewCover(article.coverImage);

            // 回显标签选中状态
            var checkedTagIds = {};
            (article.tagIds || []).forEach(function (tid) { checkedTagIds[tid] = true; });
            document.querySelectorAll('input[name="f-tag"]').forEach(function (box) {
                box.checked = !!checkedTagIds[box.value];
            });
            CmsCommon.openModal('article-modal');
        }).catch(function () {
            CmsCommon.toast('加载文章详情失败', 'error');
        });
    }

    function previewCover(url) {
        var img = document.getElementById('f-cover-preview');
        if (url) {
            img.src = url;
            img.style.display = 'block';
            img.onerror = function () { img.style.display = 'none'; };
        } else {
            img.style.display = 'none';
        }
    }

    /** 表单校验 */
    function validateForm() {
        var title = document.getElementById('f-title').value.trim();
        var categoryId = document.getElementById('f-category').value;
        var ok = true;
        document.getElementById('tip-title').textContent = '';
        document.getElementById('tip-category').textContent = '';
        if (!title) {
            document.getElementById('tip-title').textContent = '文章标题不能为空';
            ok = false;
        } else if (title.length > 200) {
            document.getElementById('tip-title').textContent = '文章标题长度不能超过 200 个字符';
            ok = false;
        }
        if (!categoryId) {
            document.getElementById('tip-category').textContent = '所属分类不能为空';
            ok = false;
        }
        return ok;
    }

    /** 保存文章（草稿或提交审核） */
    function saveArticle(submit) {
        if (!validateForm()) {
            return;
        }
        var tagIds = [];
        document.querySelectorAll('input[name="f-tag"]:checked').forEach(function (box) {
            tagIds.push(parseInt(box.value, 10));
        });
        var payload = {
            id: document.getElementById('f-id').value ? parseInt(document.getElementById('f-id').value, 10) : null,
            title: document.getElementById('f-title').value.trim(),
            categoryId: parseInt(document.getElementById('f-category').value, 10),
            articleType: parseInt(document.getElementById('f-type').value, 10),
            summary: document.getElementById('f-summary').value.trim(),
            content: document.getElementById('f-content').value,
            coverImage: document.getElementById('f-cover').value.trim(),
            source: document.getElementById('f-source').value.trim(),
            sortNo: parseInt(document.getElementById('f-sort').value, 10) || 0,
            isRecommend: parseInt(document.getElementById('f-recommend').value, 10) || 0,
            tagIds: tagIds
        };

        var promise = payload.id
            ? CmsRequest.put('/api/articles', payload)
            : CmsRequest.post('/api/articles', payload);

        promise.then(function () {
            CmsCommon.toast(submit ? '已保存并提交审核' : '草稿保存成功', 'success');
            CmsCommon.closeModal('article-modal');
            if (submit && payload.id) {
                // 编辑后再点提交，额外调一次提交审核
                return CmsRequest.post('/api/articles/' + payload.id + '/submit');
            }
            return null;
        }).then(function () {
            loadList();
        }).catch(function () {
            // 错误已由 request 层统一 toast
        });
    }

    /** 提交审核 */
    function submitForAudit(id) {
        CmsCommon.confirm('确认要将该文章提交审核吗？提交后不可再编辑。', '提交审核').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.post('/api/articles/' + id + '/submit').then(function () {
                CmsCommon.toast('已提交审核', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    /** 切换置顶状态 */
    function toggleTop(id) {
        CmsCommon.confirm('确认要切换该文章的置顶状态吗？', '置顶操作').then(function (ok) {
            if (!ok) { return; }
            CmsRequest.put('/api/articles/' + id + '/top', {}).then(function () {
                CmsCommon.toast('置顶状态已更新', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    /** 打开审核弹窗 */
    var auditingArticleId = null;
    function openAuditModal(id) {
        CmsRequest.get('/api/articles/' + id).then(function (result) {
            auditingArticleId = id;
            document.getElementById('audit-title').textContent = result.data.title || '';
            document.getElementById('audit-status').value = '2';
            document.getElementById('audit-reason').value = '';
            CmsCommon.openModal('audit-modal');
        }).catch(function () {});
    }

    function confirmAudit() {
        if (!auditingArticleId) {
            return;
        }
        var payload = {
            status: parseInt(document.getElementById('audit-status').value, 10),
            reason: document.getElementById('audit-reason').value.trim()
        };
        if (payload.status === 3 && !payload.reason) {
            CmsCommon.toast('驳回时请填写驳回原因', 'warning');
            return;
        }
        CmsRequest.post('/api/articles/' + auditingArticleId + '/audit', payload).then(function () {
            CmsCommon.toast('审核完成', 'success');
            CmsCommon.closeModal('audit-modal');
            loadList();
        }).catch(function () {});
    }

    /** 删除单条 */
    function deleteArticle(id) {
        CmsCommon.confirm('确认要删除该文章吗？删除后不可恢复。', '删除确认').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.del('/api/articles/' + id).then(function () {
                CmsCommon.toast('删除成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    /** 批量发布/下架 */
    function batchOperate(url, message) {
        var ids = getCheckedIds();
        if (ids.length === 0) {
            CmsCommon.toast('请先勾选要操作的文章', 'warning');
            return;
        }
        CmsCommon.confirm(message + '（共 ' + ids.length + ' 篇）', '批量操作').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.post(url, { ids: ids }).then(function () {
                CmsCommon.toast('操作成功', 'success');
                loadList();
            }).catch(function () {});
        });
    }

    /** 批量删除 */
    function batchDelete() {
        var ids = getCheckedIds();
        if (ids.length === 0) {
            CmsCommon.toast('请先勾选要删除的文章', 'warning');
            return;
        }
        CmsCommon.confirm('确认要删除选中的 ' + ids.length + ' 篇文章吗？删除后不可恢复。', '批量删除').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.del('/api/articles/batch', { ids: ids.join(',') }).then(function () {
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

    /** 更新已选数量提示 */
    function updateSelectedCount() {
        var count = document.querySelectorAll('.row-check:checked').length;
        var tip = document.getElementById('selected-tip');
        if (tip) {
            tip.textContent = count > 0 ? '已选 ' + count + ' 项' : '勾选后可执行批量操作';
        }
    }

    document.addEventListener('DOMContentLoaded', init);
})();
