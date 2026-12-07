-- =====================================================================
-- cms-platform 增量升级脚本 V1.1.0
-- 适用：已按旧版 init.sql 建库的环境；新环境直接执行 init.sql 即可，无需本脚本。
-- 内容：1) sys_user 增加登录失败计数与锁定时间
--       2) 新增文章历史版本表 cms_article_history
--       3) 新增“文章版本”按钮权限并授予内容编辑角色
-- 特点：建表、权限相关语句均可重复执行；第 1 节 ALTER 语句在字段已存在时报 1060，可忽略。
-- 执行方式：mysql -u root -p cms_platform < sql/update/V1.1.0__login_lock_and_article_history.sql
-- =====================================================================
USE cms_platform;


-- 1) 登录失败自动锁定所需字段。
--    MySQL 8.0 的 ALTER TABLE ... ADD COLUMN 不支持 IF NOT EXISTS，字段已存在时会报 1060，
--    该错误可直接忽略，不影响后续语句；执行前可用下面的查询确认字段是否已存在：
--      SELECT COLUMN_NAME FROM information_schema.COLUMNS
--       WHERE TABLE_SCHEMA = 'cms_platform' AND TABLE_NAME = 'sys_user'
--         AND COLUMN_NAME IN ('fail_count','lock_time');
ALTER TABLE sys_user ADD COLUMN fail_count INT NOT NULL DEFAULT 0 COMMENT '连续登录失败次数，登录成功后清零';
ALTER TABLE sys_user ADD COLUMN lock_time DATETIME DEFAULT NULL COMMENT '自动锁定截止时间，连续失败达到阈值时写入';

-- 2) 文章历史版本表（表已存在则跳过）
CREATE TABLE IF NOT EXISTS cms_article_history (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '快照主键',
    article_id      BIGINT       NOT NULL COMMENT '所属文章ID',
    version_no      INT          NOT NULL COMMENT '版本号，同一文章内从1递增',
    title           VARCHAR(200) NOT NULL COMMENT '快照时的文章标题',
    category_id     BIGINT       DEFAULT NULL COMMENT '快照时的分类ID',
    summary         VARCHAR(500) DEFAULT NULL COMMENT '快照时的摘要',
    content         LONGTEXT     COMMENT '快照时的正文',
    cover_image     VARCHAR(255) DEFAULT NULL COMMENT '快照时的封面图',
    article_type    TINYINT      DEFAULT NULL COMMENT '快照时的文章类型',
    source          VARCHAR(100) DEFAULT NULL COMMENT '快照时的转载来源',
    source_url      VARCHAR(255) DEFAULT NULL COMMENT '快照时的原文链接',
    editor_id       BIGINT       DEFAULT NULL COMMENT '产生该版本的操作人ID',
    editor_name     VARCHAR(50)  DEFAULT NULL COMMENT '产生该版本的操作人姓名',
    change_type     VARCHAR(20)  NOT NULL DEFAULT 'edit' COMMENT '产生方式：edit编辑保存 rollback回滚前存档',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '通用状态字段，默认1',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '存档时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_history (article_id, version_no),
    KEY idx_history_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章历史版本快照表';

-- 3) “文章版本”按钮权限：不存在时写入
INSERT INTO sys_permission (permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by)
SELECT '文章版本', 20, 'content:article:history', 3, NULL, NULL, '#', 7, 1, 1, 0, 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_permission WHERE permission_code = 'content:article:history'
);

-- 授予内容编辑角色（role_id = 2）与管理员角色（role_id = 1），已存在的关联不重复写入
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT r.role_id, p.id, 0, 0
FROM (SELECT 1 AS role_id UNION ALL SELECT 2) r
INNER JOIN sys_permission p ON p.permission_code = 'content:article:history'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.role_id AND rp.permission_id = p.id
);
