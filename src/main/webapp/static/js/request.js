/* =====================================================================
   统一请求封装：基于 fetch，自动处理 JSON、Session 与未授权跳转
   ===================================================================== */

(function (global) {
    'use strict';

    var BASE_API = '';

    /**
     * 将参数对象拼接为查询字符串，自动跳过空值。
     */
    function buildQuery(params) {
        if (!params) {
            return '';
        }
        var segments = [];
        Object.keys(params).forEach(function (key) {
            var value = params[key];
            if (value === null || value === undefined || value === '') {
                return;
            }
            segments.push(encodeURIComponent(key) + '=' + encodeURIComponent(value));
        });
        return segments.length ? '?' + segments.join('&') : '';
    }

    /**
     * 核心请求方法。
     * @param {string} url 接口地址（相对路径）
     * @param {object} options fetch 配置
     */
    function request(url, options) {
        options = options || {};
        options.credentials = 'same-origin';
        options.headers = options.headers || {};

        var token = global.sessionStorage ? global.sessionStorage.getItem('cms-request-mark') : null;
        if (token) {
            options.headers['X-Request-Mark'] = token;
        }

        if (options.body && typeof options.body !== 'string' && !(options.body instanceof FormData)) {
            options.headers['Content-Type'] = 'application/json;charset=UTF-8';
            options.body = JSON.stringify(options.body);
        }

        return fetch(BASE_API + url, options).then(function (response) {
            if (response.status === 401) {
                redirectToLogin();
                return Promise.reject(new Error('登录状态已过期'));
            }
            var contentType = response.headers.get('Content-Type') || '';
            if (contentType.indexOf('application/json') === -1) {
                return response;
            }
            return response.json().then(function (result) {
                if (result.code === 401) {
                    redirectToLogin();
                    return Promise.reject(new Error(result.message || '未登录'));
                }
                if (result.code !== 200) {
                    if (global.CmsCommon && typeof global.CmsCommon.toast === 'function') {
                        global.CmsCommon.toast(result.message || '请求失败', 'error');
                    }
                    return Promise.reject(new Error(result.message || '业务异常'));
                }
                return result;
            });
        }).catch(function (error) {
            // 网络层错误
            if (error instanceof TypeError && global.CmsCommon) {
                global.CmsCommon.toast('网络连接异常，请检查服务是否启动', 'error');
            }
            return Promise.reject(error);
        });
    }

    /**
     * 未登录时统一跳转登录页，并携带回跳地址。
     */
    function redirectToLogin() {
        var current = global.location.pathname + global.location.search;
        if (current.indexOf('/pages/login.html') === -1) {
            global.location.href = getContextPath() + '/pages/login.html?redirect='
                + encodeURIComponent(current);
        }
    }

    /**
     * 获取应用上下文路径（默认部署在根路径）。
     */
    function getContextPath() {
        var path = global.location.pathname;
        if (path.indexOf('/pages/') > -1) {
            return path.substring(0, path.indexOf('/pages/'));
        }
        return '';
    }

    /** GET 请求，返回完整 Result */
    function get(url, params) {
        return request(url + buildQuery(params), {method: 'GET'});
    }

    /** POST JSON 请求 */
    function post(url, body) {
        return request(url, {method: 'POST', body: body || {}});
    }

    /** PUT JSON 请求 */
    function put(url, body) {
        return request(url, {method: 'PUT', body: body || {}});
    }

    /** DELETE 请求 */
    function del(url, params) {
        return request(url + buildQuery(params), {method: 'DELETE'});
    }

    /** 表单/文件上传 */
    function upload(url, formData) {
        return request(url, {method: 'POST', body: formData});
    }

    /** 下载文件（Blob） */
    function download(url, params) {
        return fetch(BASE_API + url + buildQuery(params), {credentials: 'same-origin'})
            .then(function (response) {
                if (!response.ok) {
                    throw new Error('文件下载失败');
                }
                return response.blob();
            });
    }

    global.CmsRequest = {
        get: get,
        post: post,
        put: put,
        del: del,
        upload: upload,
        download: download,
        buildQuery: buildQuery,
        getContextPath: getContextPath
    };
})(window);
