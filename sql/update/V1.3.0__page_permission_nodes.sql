-- =====================================================================
-- V1.3.0 页面级权限控制：补齐代码已引用但初始数据缺失的 6 个按钮权限
-- 适用范围：使用 V1.3.0 之前的 init.sql 建库、且需要保留现有数据的数据库
-- 执行方式：mysql -u root -p cms_platform < sql/update/V1.3.0__page_permission_nodes.sql
-- 说明：全部语句均可重复执行；使用 V1.3.0 及之后 init.sql 建库的无需执行
-- =====================================================================

-- 1) 标签管理下的新增、编辑、删除按钮权限
INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '标签新增', 22, 'content:tag:add', 3, NULL, NULL, '#', 1, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'content:tag:add'
);

INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '标签编辑', 22, 'content:tag:edit', 3, NULL, NULL, '#', 2, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'content:tag:edit'
);

INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '标签删除', 22, 'content:tag:delete', 3, NULL, NULL, '#', 3, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'content:tag:delete'
);

-- 2) 附件管理下的删除按钮权限
INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '附件删除', 24, 'content:attachment:delete', 3, NULL, NULL, '#', 1, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'content:attachment:delete'
);

-- 3) 运维监控下的日志删除按钮权限
INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '日志删除', 45, 'monitor:operlog:delete', 3, NULL, NULL, '#', 1, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'monitor:operlog:delete'
);

INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '登录日志删除', 46, 'monitor:loginlog:delete', 3, NULL, NULL, '#', 1, 1, 1, 1, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'monitor:loginlog:delete'
);

-- 4) 授权：内容编辑（role_id = 2）获得标签与附件的按钮权限
--    运营专员（role_id = 4）获得日志删除权限；管理员由代码直接放行，无需授权
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 2, p.id, 1, 1
FROM sys_permission p
WHERE p.permission_code IN ('content:tag:add', 'content:tag:edit', 'content:tag:delete', 'content:attachment:delete')
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = 2 AND rp.permission_id = p.id
);

INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 4, p.id, 1, 1
FROM sys_permission p
WHERE p.permission_code IN ('monitor:operlog:delete', 'monitor:loginlog:delete')
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = 4 AND rp.permission_id = p.id
  );
