package com.cms.web.tag;

import com.cms.common.SecurityUtils;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;

/**
 * 页面元素权限控制标签。
 * <p>
 * 标签体只在当前登录用户拥有任一指定权限时输出，否则整体不渲染，
 * 用于按角色显示菜单项与页面内的操作入口。permission 为英文逗号分隔的
 * 权限标识，任一满足即通过；未声明权限时按最小权限原则不输出标签体。
 * 页面路由本身的访问控制由页面控制器上的权限注解完成，
 * 本标签只负责界面元素的显示，不能替代服务端鉴权。
 * <p>
 * 用法：
 * <pre>
 * &lt;cms:auth permission="system:user:add"&gt;&lt;a href="..."&gt;新增用户&lt;/a&gt;&lt;/cms:auth&gt;
 * </pre>
 *
 * @author cms-team
 */
public class AuthTag extends SimpleTagSupport {

    /**
     * 权限标识之间的分隔符。
     */
    private static final String SEPARATOR = ",";

    private String permission;

    /**
     * 权限校验通过时输出标签体，否则跳过。
     */
    @Override
    public void doTag() throws JspException, IOException {
        String[] permissionCodes = splitPermissions();
        if (permissionCodes.length == 0) {
            return;
        }
        if (SecurityUtils.hasAnyPermission(permissionCodes)) {
            getJspBody().invoke(null);
        }
    }

    /**
     * 拆分并去除权限标识两端的空白，忽略空项。
     */
    private String[] splitPermissions() {
        if (permission == null || permission.trim().isEmpty()) {
            return new String[0];
        }
        return permission.split("\\s*" + SEPARATOR + "\\s*");
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}
