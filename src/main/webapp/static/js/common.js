/* =====================================================================
   通用前端工具：Toast、弹窗、分页、字典、菜单加载、HTML 转义
   ===================================================================== */

(function (global) {
    'use strict';

    var CmsRequest = global.CmsRequest;

    /* ---------------- Toast 消息 ---------------- */
    function ensureToastContainer() {
        var container = document.querySelector('.toast-container');
        if (!container) {
            container = document.createElement('div');
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        return container;
    }

    function toast(message, type) {
        var container = ensureToastContainer();
        var element = document.createElement('div');
        element.className = 'toast ' + (type || 'info');
        element.textContent = message;
        container.appendChild(element);
        setTimeout(function () {
            element.style.opacity = '0';
            setTimeout(function () {
                element.remove();
            }, 250);
        }, 2600);
    }

    /* ---------------- HTML 转义，防 XSS ---------------- */
    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    /* ---------------- 日期格式化 ---------------- */
    function formatDate(value, pattern) {
        if (!value) {
            return '-';
        }
        var date = new Date(value);
        if (isNaN(date.getTime())) {
            return value;
        }
        pattern = pattern || 'yyyy-MM-dd HH:mm:ss';
        var map = {
            'yyyy': date.getFullYear(),
            'MM': padZero(date.getMonth() + 1),
            'dd': padZero(date.getDate()),
            'HH': padZero(date.getHours()),
            'mm': padZero(date.getMinutes()),
            'ss': padZero(date.getSeconds())
        };
        return pattern.replace(/yyyy|MM|dd|HH|mm|ss/g, function (key) {
            return map[key];
        });
    }

    function padZero(num) {
        return num < 10 ? '0' + num : '' + num;
    }

    /* ---------------- 通用弹窗 ---------------- */
    function openModal(id) {
        var mask = typeof id === 'string' ? document.getElementById(id) : id;
        if (mask) {
            mask.classList.add('show');
        }
    }

    function closeModal(id) {
        var mask = typeof id === 'string' ? document.getElementById(id) : id;
        if (mask) {
            mask.classList.remove('show');
        }
    }

    /**
     * 确认对话框，返回 Promise<boolean>。
     */
    function confirm(message, title) {
        var mask = document.createElement('div');
        mask.className = 'modal-mask show';
        mask.innerHTML =
            '<div class="modal-box" style="width:380px;">' +
            '<div class="modal-header"><span>' + escapeHtml(title || '操作确认') + '</span></div>' +
            '<div class="modal-body">' + escapeHtml(message) + '</div>' +
            '<div class="modal-footer">' +
            '<button class="btn btn-cancel">取消</button>' +
            '<button class="btn btn-primary btn-ok">确定</button>' +
            '</div></div>';
        document.body.appendChild(mask);
        return new Promise(function (resolve) {
            mask.querySelector('.btn-cancel').onclick = function () {
                mask.remove();
                resolve(false);
            };
            mask.querySelector('.btn-ok').onclick = function () {
                mask.remove();
                resolve(true);
            };
        });
    }

    /* ---------------- 分页渲染 ---------------- */
    function renderPagination(containerId, pageResult, onPageChange) {
        var container = document.getElementById(containerId);
        if (!container) {
            return;
        }
        var current = pageResult.pageNum;
        var pages = pageResult.pages;
        var html = '<span class="page-info">共 ' + pageResult.total + ' 条 / ' + pages + ' 页</span>';
        html += '<button data-page="' + (current - 1) + '" ' + (current <= 1 ? 'disabled' : '') + '>上一页</button>';

        var start = Math.max(1, current - 2);
        var end = Math.min(pages, start + 4);
        start = Math.max(1, end - 4);
        for (var p = start; p <= end; p++) {
            html += '<button data-page="' + p + '" class="' + (p === current ? 'active' : '') + '">' + p + '</button>';
        }
        html += '<button data-page="' + (current + 1) + '" ' + (current >= pages ? 'disabled' : '') + '>下一页</button>';
        container.innerHTML = html;

        container.querySelectorAll('button[data-page]').forEach(function (btn) {
            btn.onclick = function () {
                if (btn.disabled) {
                    return;
                }
                var targetPage = parseInt(btn.getAttribute('data-page'), 10);
                if (targetPage > 0 && targetPage <= pages) {
                    onPageChange(targetPage);
                }
            };
        });
    }

    /* ---------------- 字典映射 ---------------- */
    var DICTS = {
        articleStatus: {
            0: ['草稿', 'badge-gray'],
            1: ['待审核', 'badge-warning'],
            2: ['已发布', 'badge-success'],
            3: ['审核驳回', 'badge-danger'],
            4: ['已下架', 'badge-info']
        },
        commonStatus: {
            0: ['停用', 'badge-gray'],
            1: ['启用', 'badge-success']
        },
        customerLevel: {
            1: ['普通客户', 'badge-gray'],
            2: ['银卡客户', 'badge-info'],
            3: ['金卡客户', 'badge-primary'],
            4: ['铂金客户', 'badge-warning'],
            5: ['钻石客户', 'badge-danger']
        },
        customerStatus: {
            1: ['潜在客户', 'badge-gray'],
            2: ['意向客户', 'badge-warning'],
            3: ['成交客户', 'badge-success'],
            4: ['流失客户', 'badge-danger']
        },
        commentStatus: {
            0: ['待审核', 'badge-warning'],
            1: ['已通过', 'badge-success'],
            2: ['已驳回', 'badge-danger']
        },
        gender: {
            0: ['未知', 'badge-gray'],
            1: ['男', 'badge-primary'],
            2: ['女', 'badge-info']
        }
    };

    function renderDict(dictName, code) {
        var dict = DICTS[dictName];
        if (!dict || !dict[code]) {
            return '<span class="badge badge-gray">未知</span>';
        }
        var item = dict[code];
        return '<span class="badge ' + item[1] + '">' + item[0] + '</span>';
    }

    /* ---------------- 侧边菜单加载 ---------------- */
    function loadSideMenu() {
        return CmsRequest.get('/api/auth/info').then(function (result) {
            var user = result.data;
            renderUserArea(user);
            return buildMenu(user.menus || user.routers || []);
        });
    }

    function renderUserArea(user) {
        var nameEl = document.querySelector('.user-area .username');
        if (nameEl) {
            nameEl.textContent = user.nickname || user.username;
        }
    }

    function buildMenu(menus) {
        var menuContainer = document.querySelector('.sidebar .menu');
        if (!menuContainer) {
            return;
        }
        var html = '';
        menus.forEach(function (group) {
            html += '<div class="menu-group"><div class="menu-title">'
                + escapeHtml(group.permissionName || group.title || '') + '</div>';
            (group.children || []).forEach(function (item) {
                if (item.permissionType === 3) {
                    return;
                }
                html += '<span class="menu-item" data-url="'
                    + encodeURIComponent(item.path || '') + '" data-name="'
                    + escapeHtml(item.permissionName) + '">'
                    + escapeHtml(item.permissionName) + '</span>';
            });
            html += '</div>';
        });
        menuContainer.innerHTML = html;

        menuContainer.querySelectorAll('.menu-item').forEach(function (item) {
            item.onclick = function () {
                var rawPath = decodeURIComponent(item.getAttribute('data-url'));
                selectMenu(item, rawPath);
            };
        });
    }

    /**
     * 根据菜单 path 映射到具体页面文件并在 iframe 中打开。
     */
    function selectMenu(item, rawPath) {
        document.querySelectorAll('.menu-item').forEach(function (el) {
            el.classList.remove('active');
        });
        item.classList.add('active');
        var iframe = document.getElementById('content-frame');
        if (iframe) {
            iframe.src = mapPathToPage(rawPath);
        }
    }

    /**
     * 路由路径到页面文件的映射，各页面文件名与路径对应。
     */
    function mapPathToPage(rawPath) {
        var mapping = {
            '/system/user': 'user.html',
            '/system/role': 'role.html',
            '/system/permission': 'permission.html',
            '/content/article': 'article.html',
            '/content/category': 'category.html',
            '/content/tag': 'tag.html',
            '/content/comment': 'comment.html',
            '/content/attachment': 'attachment.html',
            '/customer/customer': 'customer.html',
            '/customer/record': 'contact-record.html',
            '/monitor/dashboard': 'dashboard.html',
            '/monitor/operlog': 'operation-log.html',
            '/monitor/loginlog': 'login-log.html'
        };
        var page = mapping[rawPath] || 'dashboard.html';
        return page;
    }

    /* ---------------- 退出登录 ---------------- */
    function logout() {
        return confirm('确定要退出当前账号吗？', '退出登录').then(function (ok) {
            if (!ok) {
                return;
            }
            CmsRequest.post('/api/auth/logout').then(function () {
                global.location.href = CmsRequest.getContextPath() + '/pages/login.html';
            }).catch(function () {
                global.location.href = CmsRequest.getContextPath() + '/pages/login.html';
            });
        });
    }

    /* ---------------- 表单序列化为对象 ---------------- */
    function serializeForm(formElement) {
        var data = {};
        new FormData(formElement).forEach(function (value, key) {
            data[key] = value;
        });
        return data;
    }

    /** 清空表单 */
    function resetForm(formElement) {
        if (formElement) {
            formElement.reset();
            formElement.querySelectorAll('.form-tip').forEach(function (tip) {
                tip.textContent = '';
            });
        }
    }

    global.CmsCommon = {
        toast: toast,
        escapeHtml: escapeHtml,
        formatDate: formatDate,
        openModal: openModal,
        closeModal: closeModal,
        confirm: confirm,
        renderPagination: renderPagination,
        renderDict: renderDict,
        loadSideMenu: loadSideMenu,
        mapPathToPage: mapPathToPage,
        logout: logout,
        serializeForm: serializeForm,
        resetForm: resetForm
    };
})(window);
