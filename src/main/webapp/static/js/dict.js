/* =====================================================================
   前端字典工具：集中维护枚举值与文本、颜色的映射，供表格翻译与下拉渲染
   与后端 com.cms.common.enums 保持一致
   ===================================================================== */

(function (global) {
    'use strict';

    /**
     * 字典定义：每个字典包含 value、label、可选 type（标签样式）
     */
    var DICTIONARIES = {
        // 文章状态：0草稿 1待审核 2已发布 3驳回 4已下架
        articleStatus: [
            {value: 0, label: '草稿', type: 'info'},
            {value: 1, label: '待审核', type: 'warning'},
            {value: 2, label: '已发布', type: 'success'},
            {value: 3, label: '审核驳回', type: 'danger'},
            {value: 4, label: '已下架', type: 'info'}
        ],
        // 文章类型：1原创 2转载 3翻译
        articleType: [
            {value: 1, label: '原创', type: 'success'},
            {value: 2, label: '转载', type: 'warning'},
            {value: 3, label: '翻译', type: 'info'}
        ],
        // 通用启停状态
        commonStatus: [
            {value: 0, label: '停用', type: 'danger'},
            {value: 1, label: '启用', type: 'success'}
        ],
        // 性别
        gender: [
            {value: 0, label: '未知', type: 'info'},
            {value: 1, label: '男', type: 'primary'},
            {value: 2, label: '女', type: 'danger'}
        ],
        // 客户等级：1普通 2银卡 3金卡 4铂金 5钻石
        customerLevel: [
            {value: 1, label: '普通客户', type: 'info'},
            {value: 2, label: '银卡客户', type: 'primary'},
            {value: 3, label: '金卡客户', type: 'warning'},
            {value: 4, label: '铂金客户', type: 'success'},
            {value: 5, label: '钻石客户', type: 'danger'}
        ],
        // 客户来源
        customerSource: [
            {value: 1, label: '官网', type: 'primary'},
            {value: 2, label: '广告', type: 'warning'},
            {value: 3, label: '电话', type: 'info'},
            {value: 4, label: '线下活动', type: 'success'},
            {value: 5, label: '转介绍', type: 'primary'},
            {value: 6, label: '展会', type: 'warning'},
            {value: 7, label: '其它', type: 'info'}
        ],
        // 客户状态：1潜在 2意向 3成交 4流失
        customerStatus: [
            {value: 1, label: '潜在客户', type: 'info'},
            {value: 2, label: '意向客户', type: 'warning'},
            {value: 3, label: '成交客户', type: 'success'},
            {value: 4, label: '流失客户', type: 'danger'}
        ],
        // 评论状态
        commentStatus: [
            {value: 0, label: '待审核', type: 'warning'},
            {value: 1, label: '已通过', type: 'success'},
            {value: 2, label: '已驳回', type: 'danger'}
        ],
        // 跟进方式
        contactType: [
            {value: 1, label: '电话', type: 'primary'},
            {value: 2, label: '邮件', type: 'info'},
            {value: 3, label: '拜访', type: 'success'},
            {value: 4, label: '线上会议', type: 'warning'},
            {value: 5, label: '即时通讯', type: 'info'},
            {value: 6, label: '其它', type: 'info'}
        ],
        // 跟进结果
        resultStatus: [
            {value: 1, label: '有效', type: 'success'},
            {value: 2, label: '无效', type: 'danger'},
            {value: 3, label: '待跟进', type: 'warning'}
        ],
        // 附件类型
        attachmentType: [
            {value: 1, label: '图片', type: 'primary'},
            {value: 2, label: '文档', type: 'info'},
            {value: 3, label: '视频', type: 'warning'},
            {value: 4, label: '音频', type: 'success'},
            {value: 5, label: '压缩包', type: 'info'},
            {value: 6, label: '其它', type: 'info'}
        ],
        // 权限类型：1目录 2菜单 3按钮
        permissionType: [
            {value: 1, label: '目录', type: 'primary'},
            {value: 2, label: '菜单', type: 'success'},
            {value: 3, label: '按钮', type: 'warning'}
        ]
    };

    /**
     * 获取整份字典。
     */
    function getDict(name) {
        return DICTIONARIES[name] || [];
    }

    /**
     * 按值查找字典项。
     */
    function findItem(name, value) {
        var list = getDict(name);
        for (var i = 0; i < list.length; i++) {
            if (String(list[i].value) === String(value)) {
                return list[i];
            }
        }
        return null;
    }

    /**
     * 翻译值为文本，未命中返回默认占位。
     */
    function label(name, value, defaultText) {
        var item = findItem(name, value);
        if (item) {
            return item.label;
        }
        return defaultText === undefined ? '-' : defaultText;
    }

    /**
     * 渲染为带样式的标签 HTML（需配合 common.css 的 .tag 样式）。
     */
    function tag(name, value) {
        var item = findItem(name, value);
        if (!item) {
            return '<span class="tag tag-info">-</span>';
        }
        return '<span class="tag tag-' + item.type + '">' + item.label + '</span>';
    }

    /**
     * 生成下拉选项 HTML，支持空选项与选中值。
     */
    function options(name, selectedValue, withEmpty) {
        var html = '';
        if (withEmpty) {
            html += '<option value="">全部</option>';
        }
        getDict(name).forEach(function (item) {
            var selected = String(item.value) === String(selectedValue) ? ' selected' : '';
            html += '<option value="' + item.value + '"' + selected + '>'
                + item.label + '</option>';
        });
        return html;
    }

    /**
     * 将字典值数组转换为 value 列表，便于批量处理。
     */
    function values(name) {
        return getDict(name).map(function (item) {
            return item.value;
        });
    }

    /**
     * 判断某值是否在合法字典内，用于前端校验。
     */
    function isValid(name, value) {
        return findItem(name, value) !== null;
    }

    global.CmsDict = {
        getDict: getDict,
        findItem: findItem,
        label: label,
        tag: tag,
        options: options,
        values: values,
        isValid: isValid
    };
})(window);
