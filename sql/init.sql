

DROP DATABASE IF EXISTS cms_platform;
CREATE DATABASE cms_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE cms_platform;


DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username         VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password         VARCHAR(64)  NOT NULL COMMENT '加盐哈希后的密码摘要',
    salt             VARCHAR(32)  NOT NULL COMMENT '用户专属密码盐值',
    nickname         VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    real_name        VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    gender           TINYINT      NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    email            VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone            VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar           VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    department       VARCHAR(100) DEFAULT NULL COMMENT '所属部门',
    position         VARCHAR(100) DEFAULT NULL COMMENT '岗位',
    status           TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：0停用 1正常 2锁定',
    remark           VARCHAR(255) DEFAULT NULL COMMENT '备注',
    last_login_time  DATETIME     DEFAULT NULL COMMENT '最近登录时间',
    last_login_ip    VARCHAR(50)  DEFAULT NULL COMMENT '最近登录IP',
    fail_count       INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数，登录成功后清零',
    lock_time        DATETIME     DEFAULT NULL COMMENT '自动锁定截止时间，连续失败达到阈值时写入',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by        BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    update_by        BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    deleted          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    KEY idx_sys_user_phone (phone),
    KEY idx_sys_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ---------------------------------------------------------------------
-- 2. 角色表 sys_role
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色主键',
    role_name    VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code    VARCHAR(50) NOT NULL COMMENT '角色编码',
    role_sort    INT         NOT NULL DEFAULT 0 COMMENT '显示排序',
    data_scope   TINYINT     NOT NULL DEFAULT 1 COMMENT '数据范围：1全部 2本部门 3本人',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by    BIGINT      NOT NULL DEFAULT 0 COMMENT '创建人ID',
    update_by    BIGINT      NOT NULL DEFAULT 0 COMMENT '更新人ID',
    deleted      TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- ---------------------------------------------------------------------
-- 3. 权限表 sys_permission（树形菜单/按钮）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限主键',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    parent_id       BIGINT       NOT NULL DEFAULT 0 COMMENT '父级ID，0为根',
    permission_code VARCHAR(100) DEFAULT NULL COMMENT '权限标识，如 content:article:add',
    permission_type TINYINT      NOT NULL DEFAULT 2 COMMENT '类型：1目录 2菜单 3按钮',
    path            VARCHAR(200) DEFAULT NULL COMMENT '前端路由地址',
    component       VARCHAR(200) DEFAULT NULL COMMENT '前端组件路径',
    icon            VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    sort_no         INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    visible         TINYINT      NOT NULL DEFAULT 1 COMMENT '是否可见：0隐藏 1显示',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
    remark          VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_sys_perm_parent (parent_id),
    KEY idx_sys_perm_code (permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表（目录/菜单/按钮树）';

-- ---------------------------------------------------------------------
-- 4. 用户角色关联表 sys_user_role
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id          BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT  NOT NULL COMMENT '用户ID',
    role_id     BIGINT  NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by   BIGINT  NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by   BIGINT  NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_ur_role (role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色多对多关联表';

-- ---------------------------------------------------------------------
-- 5. 角色权限关联表 sys_role_permission
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id            BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id       BIGINT  NOT NULL COMMENT '角色ID',
    permission_id BIGINT  NOT NULL COMMENT '权限ID',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by     BIGINT  NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by     BIGINT  NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted       TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    KEY idx_rp_permission (permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限多对多关联表';

-- ---------------------------------------------------------------------
-- 6. 登录日志表 sys_login_log
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username       VARCHAR(50)  NOT NULL COMMENT '登录账号',
    login_ip       VARCHAR(50)  DEFAULT NULL COMMENT '登录IP',
    login_location VARCHAR(200) DEFAULT NULL COMMENT '登录地点',
    browser        VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    os             VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '结果：0成功 1失败',
    message        VARCHAR(255) DEFAULT NULL COMMENT '提示信息',
    login_time     DATETIME     NOT NULL COMMENT '登录时间',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by      BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by      BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_loginlog_username (username),
    KEY idx_loginlog_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户登录日志表';

-- =====================================================================
-- 二、内容管理域建表
-- =====================================================================

-- ---------------------------------------------------------------------
-- 7. 文章分类表 cms_category（多级树形）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_category;
CREATE TABLE cms_category (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类主键',
    category_name  VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id      BIGINT       NOT NULL DEFAULT 0 COMMENT '父分类ID，0为根',
    category_code  VARCHAR(50)  DEFAULT NULL COMMENT '分类编码',
    sort_no        INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    icon           VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    description    VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    article_count  INT          NOT NULL DEFAULT 0 COMMENT '该分类文章数量',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by      BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by      BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_category_parent (parent_id),
    KEY idx_category_code (category_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章多级分类表';

-- ---------------------------------------------------------------------
-- 8. 文章表 cms_article
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_article;
CREATE TABLE cms_article (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文章主键',
    title           VARCHAR(200) NOT NULL COMMENT '文章标题',
    category_id     BIGINT       NOT NULL COMMENT '所属分类ID',
    author_id       BIGINT       DEFAULT NULL COMMENT '作者用户ID',
    author_name     VARCHAR(50)  DEFAULT NULL COMMENT '作者姓名冗余',
    summary         VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    content         LONGTEXT     COMMENT '正文内容',
    cover_image     VARCHAR(255) DEFAULT NULL COMMENT '封面图地址',
    article_type    TINYINT      NOT NULL DEFAULT 1 COMMENT '类型：1原创 2转载 3翻译',
    source          VARCHAR(100) DEFAULT NULL COMMENT '转载来源',
    source_url      VARCHAR(255) DEFAULT NULL COMMENT '原文链接',
    view_count      INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count      INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    comment_count   INT          NOT NULL DEFAULT 0 COMMENT '评论数',
    favorite_count  INT          NOT NULL DEFAULT 0 COMMENT '收藏数',
    sort_no         INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    is_top          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶：0否 1是',
    is_recommend    TINYINT      NOT NULL DEFAULT 0 COMMENT '是否推荐：0否 1是',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1待审核 2已发布 3审核驳回 4已下架',
    audit_user_id   BIGINT       DEFAULT NULL COMMENT '审核人ID',
    audit_time      DATETIME     DEFAULT NULL COMMENT '审核时间',
    audit_opinion   VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    publish_time    DATETIME     DEFAULT NULL COMMENT '发布时间',
    off_time        DATETIME     DEFAULT NULL COMMENT '下架时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_article_category (category_id),
    KEY idx_article_author (author_id),
    KEY idx_article_status (status),
    KEY idx_article_publish (publish_time),
    CONSTRAINT fk_article_category FOREIGN KEY (category_id) REFERENCES cms_category (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_article_author FOREIGN KEY (author_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CMS文章主表';

-- ---------------------------------------------------------------------
-- 8.1 文章历史版本表 cms_article_history（文章修改后由切面自动写入快照）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_article_history;
CREATE TABLE cms_article_history (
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

-- ---------------------------------------------------------------------
-- 9. 标签表 cms_tag
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_tag;
CREATE TABLE cms_tag (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '标签主键',
    tag_name      VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_color     VARCHAR(20) DEFAULT NULL COMMENT '标签展示颜色',
    article_count INT         NOT NULL DEFAULT 0 COMMENT '关联文章数',
    remark        VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by     BIGINT      NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by     BIGINT      NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted       TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签表';

-- ---------------------------------------------------------------------
-- 10. 文章标签关联表 cms_article_tag
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_article_tag;
CREATE TABLE cms_article_tag (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id  BIGINT   NOT NULL COMMENT '文章ID',
    tag_id      BIGINT   NOT NULL COMMENT '标签ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by   BIGINT   NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by   BIGINT   NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted     TINYINT  NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_tag (article_id, tag_id),
    KEY idx_at_tag (tag_id),
    CONSTRAINT fk_at_article FOREIGN KEY (article_id) REFERENCES cms_article (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_at_tag FOREIGN KEY (tag_id) REFERENCES cms_tag (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签多对多关联表';

-- ---------------------------------------------------------------------
-- 11. 评论表 cms_comment（支持楼中楼）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_comment;
CREATE TABLE cms_comment (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '评论主键',
    article_id        BIGINT        NOT NULL COMMENT '文章ID',
    user_id           BIGINT        DEFAULT NULL COMMENT '评论用户ID',
    parent_id         BIGINT        NOT NULL DEFAULT 0 COMMENT '父评论ID，0为一级评论',
    reply_to_user_id  BIGINT        DEFAULT NULL COMMENT '被回复用户ID',
    nickname          VARCHAR(50)   DEFAULT NULL COMMENT '评论人昵称冗余',
    content           VARCHAR(1000) NOT NULL COMMENT '评论内容',
    like_count        INT           NOT NULL DEFAULT 0 COMMENT '点赞数',
    status            TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已驳回',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_comment_article (article_id),
    KEY idx_comment_parent (parent_id),
    KEY idx_comment_status (status),
    CONSTRAINT fk_comment_article FOREIGN KEY (article_id) REFERENCES cms_article (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章评论表';

-- ---------------------------------------------------------------------
-- 12. 附件表 cms_attachment
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_attachment;
CREATE TABLE cms_attachment (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '附件主键',
    article_id       BIGINT       DEFAULT NULL COMMENT '所属文章ID',
    file_name        VARCHAR(200) NOT NULL COMMENT '原始文件名',
    file_path        VARCHAR(255) NOT NULL COMMENT '服务器存储路径',
    file_url         VARCHAR(255) DEFAULT NULL COMMENT '访问URL',
    file_size        BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    file_type        TINYINT      NOT NULL DEFAULT 6 COMMENT '类型：1图片 2文档 3视频 4音频 5压缩包 6其它',
    file_ext         VARCHAR(20)  DEFAULT NULL COMMENT '扩展名',
    mime_type        VARCHAR(100) DEFAULT NULL COMMENT 'MIME类型',
    download_count   INT          NOT NULL DEFAULT 0 COMMENT '下载次数',
    upload_user_id   BIGINT       DEFAULT NULL COMMENT '上传人ID',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by        BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by        BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_attachment_article (article_id),
    KEY idx_attachment_type (file_type),
    CONSTRAINT fk_attachment_article FOREIGN KEY (article_id) REFERENCES cms_article (id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_attachment_user FOREIGN KEY (upload_user_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章附件资源表';

-- =====================================================================
-- 三、客户关系域与运维表
-- =====================================================================

-- ---------------------------------------------------------------------
-- 13. 客户表 cms_customer
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_customer;
CREATE TABLE cms_customer (
    id                BIGINT         NOT NULL AUTO_INCREMENT COMMENT '客户主键',
    customer_name     VARCHAR(100)   NOT NULL COMMENT '客户名称',
    customer_code     VARCHAR(50)    NOT NULL COMMENT '客户编号',
    company_name      VARCHAR(150)   DEFAULT NULL COMMENT '公司名称',
    contact_person    VARCHAR(50)    DEFAULT NULL COMMENT '联系人',
    phone             VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    email             VARCHAR(100)   DEFAULT NULL COMMENT '邮箱',
    gender            TINYINT        NOT NULL DEFAULT 0 COMMENT '联系人性别：0未知 1男 2女',
    level             TINYINT        NOT NULL DEFAULT 1 COMMENT '客户等级：1普通 2银卡 3金卡 4铂金 5钻石',
    source            TINYINT        NOT NULL DEFAULT 7 COMMENT '来源：1官网 2广告 3电话 4线下活动 5转介绍 6展会 7其它',
    status            TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1潜在 2意向 3成交 4流失',
    industry          VARCHAR(100)   DEFAULT NULL COMMENT '所属行业',
    website           VARCHAR(255)   DEFAULT NULL COMMENT '客户官网',
    address           VARCHAR(255)   DEFAULT NULL COMMENT '详细地址',
    region            VARCHAR(100)   DEFAULT NULL COMMENT '所在地区',
    owner_user_id     BIGINT         DEFAULT NULL COMMENT '负责人用户ID',
    deal_amount       DECIMAL(14, 2) NOT NULL DEFAULT 0.00 COMMENT '累计成交金额',
    deal_time         DATETIME       DEFAULT NULL COMMENT '最近成交时间',
    next_contact_time DATETIME       DEFAULT NULL COMMENT '下次联系时间',
    credit_code        VARCHAR(50)    DEFAULT NULL COMMENT '统一社会信用代码',
    remark            VARCHAR(500)   DEFAULT NULL COMMENT '备注',
    create_time       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by         BIGINT         NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by         BIGINT         NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted          TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_code (customer_code),
    KEY idx_customer_owner (owner_user_id),
    KEY idx_customer_status (status),
    KEY idx_customer_level (level),
    KEY idx_customer_source (source),
    KEY idx_customer_phone (phone),
    CONSTRAINT fk_customer_owner FOREIGN KEY (owner_user_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户关系管理主表';

-- ---------------------------------------------------------------------
-- 14. 客户跟进记录表 cms_contact_record
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS cms_contact_record;
CREATE TABLE cms_contact_record (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '跟进记录主键',
    customer_id       BIGINT        NOT NULL COMMENT '客户ID',
    contact_type      TINYINT       NOT NULL DEFAULT 6 COMMENT '跟进方式：1电话 2邮件 3拜访 4线上会议 5即时通讯 6其它',
    contact_time      DATETIME      NOT NULL COMMENT '跟进时间',
    contact_user_id   BIGINT        DEFAULT NULL COMMENT '跟进人用户ID',
    contact_person    VARCHAR(50)   DEFAULT NULL COMMENT '对接联系人',
    contact_phone     VARCHAR(20)   DEFAULT NULL COMMENT '联系电话',
    title             VARCHAR(200)  DEFAULT NULL COMMENT '跟进主题',
    content           VARCHAR(2000) NOT NULL COMMENT '跟进详情',
    next_plan         VARCHAR(500)  DEFAULT NULL COMMENT '后续计划',
    next_contact_time DATETIME      DEFAULT NULL COMMENT '下次联系时间',
    location          VARCHAR(200)  DEFAULT NULL COMMENT '跟进地点',
    result_status     TINYINT       NOT NULL DEFAULT 3 COMMENT '结果：1有效 2无效 3待跟进',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_record_customer (customer_id),
    KEY idx_record_time (contact_time),
    KEY idx_record_user (contact_user_id),
    CONSTRAINT fk_record_customer FOREIGN KEY (customer_id) REFERENCES cms_customer (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_record_user FOREIGN KEY (contact_user_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户跟进记录表';

-- ---------------------------------------------------------------------
-- 15. 系统操作日志表 sys_operation_log
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '操作日志主键',
    title           VARCHAR(100)  DEFAULT NULL COMMENT '功能模块/标题',
    business_type   TINYINT       NOT NULL DEFAULT 0 COMMENT '业务类型：0其它 1新增 2修改 3删除 4查询 5导出 6审核 7登录 8退出 9授权',
    method          VARCHAR(255)  DEFAULT NULL COMMENT '类与方法签名',
    request_method  VARCHAR(10)   DEFAULT NULL COMMENT 'HTTP方式',
    request_url     VARCHAR(255)  DEFAULT NULL COMMENT '请求URL',
    request_param   TEXT          COMMENT '请求参数JSON',
    response_result TEXT          COMMENT '响应结果摘要',
    oper_ip         VARCHAR(50)   DEFAULT NULL COMMENT '操作IP',
    oper_user_id    BIGINT        DEFAULT NULL COMMENT '操作人ID',
    oper_user_name  VARCHAR(50)   DEFAULT NULL COMMENT '操作人账号',
    cost_time       BIGINT        NOT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
    error_msg       VARCHAR(2000) DEFAULT NULL COMMENT '异常摘要',
    status          TINYINT       NOT NULL DEFAULT 0 COMMENT '执行结果：0正常 1异常',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    update_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (id),
    KEY idx_operlog_user (oper_user_id),
    KEY idx_operlog_time (create_time),
    KEY idx_operlog_type (business_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';
-- =====================================================================
-- 初始化数据（随 init.sql 一并执行）
-- =====================================================================

-- ---------- 用户（密码均为加盐哈希，初始口令见部署说明） ----------
INSERT INTO sys_user (id, username, password, salt, nickname, real_name, gender, email, phone, avatar, department, position, status, remark, last_login_time, last_login_ip, create_by, update_by) VALUES
(1, 'admin',    '6b2870b5340ee0255a5bdb7c6fbec64c', 'CmsAdmin2026', '平台管理员', '系统管理员', 1, 'admin@cms-platform.com',    '13800000001', '/static/images/avatar1.png', '信息技术部', '系统管理员', 1, '内置超级管理员，请勿删除', '2026-10-30 08:30:12', '127.0.0.1', 0, 0),
(2, 'editor',   '33bf73711064eae158f7eaba8a0c5c13', 'EditorSalt9',  '内容编辑',   '李文编',     2, 'editor@cms-platform.com',   '13800000002', '/static/images/avatar2.png', '内容运营部', '内容编辑',   1, '负责文章采编与发布',       '2026-10-29 18:02:44', '192.168.1.21', 1, 1),
(3, 'auditor',  '52befd983b99e87f0988f823188250c6', 'AuditSalt7',   '审核专员',   '王审核',     1, 'auditor@cms-platform.com',  '13800000003', '/static/images/avatar3.png', '内容运营部', '审核专员',   1, '负责文章与评论审核',       '2026-10-30 09:15:03', '192.168.1.22', 1, 1),
(4, 'operator', '34f64e897f648a6131b8f177961c6062', 'OperSalt11',   '运营专员',   '张运营',     2, 'operator@cms-platform.com', '13800000004', '/static/images/avatar4.png', '客户成功部', '客户运营',   1, '负责客户跟进与关系维护',   '2026-10-30 09:02:55', '192.168.1.23', 1, 1),
(5, 'normal',   'ea7dfe0cd407f9fa03d11ffccf49f33e', 'UserSalt13',   '普通用户',   '赵普通',     1, 'normal@cms-platform.com',   '13800000005', '/static/images/avatar5.png', '外部用户',   '注册用户',   1, '前台自主注册用户',         NULL,                    NULL,          0, 0);

-- ---------- 角色 ----------
INSERT INTO sys_role (id, role_name, role_code, role_sort, data_scope, status, remark, create_by, update_by) VALUES
(1, '超级管理员', 'admin',    1, 1, 1, '拥有平台全部权限',       0, 0),
(2, '内容编辑',   'editor',   2, 3, 1, '负责文章与分类内容维护', 1, 1),
(3, '审核专员',   'auditor',  3, 1, 1, '负责内容与评论审核',     1, 1),
(4, '运营专员',   'operator', 4, 2, 1, '负责客户关系与运营',     1, 1),
(5, '普通用户',   'visitor',  5, 3, 1, '仅具备基础浏览权限',     0, 0);

-- ---------- 权限节点（47 个，目录/菜单/按钮三级树） ----------
INSERT INTO sys_permission (id, permission_name, parent_id, permission_code, permission_type, path, component, icon, sort_no, visible, status, create_by, update_by) VALUES
(1,  '系统管理', 0, 'system',               1, '/system',              'Layout',                  'setting',   1,  1, 1, 0, 0),
(2,  '内容管理', 0, 'content',              1, '/content',             'Layout',                  'document', 2,  1, 1, 0, 0),
(3,  '客户管理', 0, 'customer',             1, '/customer',            'Layout',                  'team',     3,  1, 1, 0, 0),
(4,  '运维监控', 0, 'monitor',              1, '/monitor',             'Layout',                  'monitor',  4,  1, 1, 0, 0),
(5,  '用户管理', 1, 'system:user:list',     2, '/system/user',         'system/user/index',       'user',     1,  1, 1, 1, 1),
(6,  '角色管理', 1, 'system:role:list',     2, '/system/role',         'system/role/index',       'peoples',  2,  1, 1, 1, 1),
(7,  '权限管理', 1, 'system:permission:list', 2, '/system/permission', 'system/permission/index', 'tree-table', 3, 1, 1, 1, 1),
(8,  '用户新增', 5, 'system:user:add',      3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(9,  '用户编辑', 5, 'system:user:edit',     3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(10, '用户删除', 5, 'system:user:delete',   3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(11, '重置密码', 5, 'system:user:reset',    3, NULL, NULL, '#', 4, 1, 1, 1, 1),
(12, '分配角色', 5, 'system:user:grant',    3, NULL, NULL, '#', 5, 1, 1, 1, 1),
(13, '角色新增', 6, 'system:role:add',      3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(14, '角色编辑', 6, 'system:role:edit',     3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(15, '角色删除', 6, 'system:role:delete',   3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(16, '分配权限', 6, 'system:role:grant',    3, NULL, NULL, '#', 4, 1, 1, 1, 1),
(17, '权限新增', 7, 'system:permission:add',  3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(18, '权限编辑', 7, 'system:permission:edit', 3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(19, '权限删除', 7, 'system:permission:delete', 3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(20, '文章管理', 2, 'content:article:list',  2, '/content/article',  'content/article/index',  'edit',     1, 1, 1, 1, 1),
(21, '分类管理', 2, 'content:category:list', 2, '/content/category', 'content/category/index', 'tree',     2, 1, 1, 1, 1),
(22, '标签管理', 2, 'content:tag:list',      2, '/content/tag',      'content/tag/index',      'tag',      3, 1, 1, 1, 1),
(23, '评论管理', 2, 'content:comment:list',  2, '/content/comment',  'content/comment/index',  'message',  4, 1, 1, 1, 1),
(24, '附件管理', 2, 'content:attachment:list', 2, '/content/attachment', 'content/attachment/index', 'upload', 5, 1, 1, 1, 1),
(25, '文章新增', 20, 'content:article:add',    3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(26, '文章编辑', 20, 'content:article:edit',   3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(27, '文章删除', 20, 'content:article:delete', 3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(28, '文章发布', 20, 'content:article:publish', 3, NULL, NULL, '#', 4, 1, 1, 1, 1),
(29, '文章下架', 20, 'content:article:offline', 3, NULL, NULL, '#', 5, 1, 1, 1, 1),
(30, '文章审核', 20, 'content:article:audit',   3, NULL, NULL, '#', 6, 1, 1, 1, 1),
(47, '文章版本', 20, 'content:article:history', 3, NULL, NULL, '#', 7, 1, 1, 1, 1),
(31, '分类新增', 21, 'content:category:add',    3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(32, '分类编辑', 21, 'content:category:edit',   3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(33, '分类删除', 21, 'content:category:delete', 3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(34, '评论审核', 23, 'content:comment:audit',   3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(35, '评论删除', 23, 'content:comment:delete',  3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(36, '客户管理', 3, 'customer:customer:list', 2, '/customer/customer', 'customer/customer/index', 'user', 1, 1, 1, 1, 1),
(37, '跟进记录', 3, 'customer:record:list',   2, '/customer/record',   'customer/record/index',   'phone', 2, 1, 1, 1, 1),
(38, '客户新增', 36, 'customer:customer:add',    3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(39, '客户编辑', 36, 'customer:customer:edit',   3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(40, '客户删除', 36, 'customer:customer:delete', 3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(41, '分配负责人', 36, 'customer:customer:assign', 3, NULL, NULL, '#', 4, 1, 1, 1, 1),
(42, '跟进新增', 37, 'customer:record:add',    3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(43, '跟进删除', 37, 'customer:record:delete', 3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(44, '仪表盘',   4, 'monitor:dashboard:list', 2, '/monitor/dashboard', 'monitor/dashboard/index', 'dashboard', 1, 1, 1, 1, 1),
(45, '操作日志', 4, 'monitor:operlog:list',   2, '/monitor/operlog',   'monitor/operlog/index',   'log', 2, 1, 1, 1, 1),
(46, '登录日志', 4, 'monitor:loginlog:list',  2, '/monitor/loginlog',  'monitor/loginlog/index',  'login', 3, 1, 1, 1, 1),
(48, '标签新增', 22, 'content:tag:add',      3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(49, '标签编辑', 22, 'content:tag:edit',     3, NULL, NULL, '#', 2, 1, 1, 1, 1),
(50, '标签删除', 22, 'content:tag:delete',   3, NULL, NULL, '#', 3, 1, 1, 1, 1),
(51, '附件删除', 24, 'content:attachment:delete', 3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(52, '日志删除', 45, 'monitor:operlog:delete',  3, NULL, NULL, '#', 1, 1, 1, 1, 1),
(53, '登录日志删除', 46, 'monitor:loginlog:delete', 3, NULL, NULL, '#', 1, 1, 1, 1, 1);

-- ---------- 用户角色关联 ----------
INSERT INTO sys_user_role (user_id, role_id, create_by, update_by) VALUES
(1, 1, 0, 0),
(2, 2, 1, 1),
(3, 3, 1, 1),
(4, 4, 1, 1),
(5, 5, 0, 0);

-- ---------- 角色权限关联：管理员拥有全部权限 ----------
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 1, p.id, 0, 0 FROM sys_permission p;

-- 内容编辑：内容目录 + 文章/分类/标签/评论/附件菜单 + 文章、分类、标签与附件相关按钮
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 2, p.id, 1, 1 FROM sys_permission p
WHERE p.id IN (2, 20, 21, 22, 23, 24, 25, 26, 27, 28, 31, 32, 33, 34, 35, 47, 48, 49, 50, 51);

-- 审核专员：内容目录 + 文章/评论菜单 + 审核按钮
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 3, p.id, 1, 1 FROM sys_permission p
WHERE p.id IN (2, 20, 23, 30, 34);

-- 运营专员：客户域 + 运维监控 + 仪表盘与日志（含日志清理）
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 4, p.id, 1, 1 FROM sys_permission p
WHERE p.id IN (3, 4, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 52, 53);

-- 普通用户：内容目录与只读菜单
INSERT INTO sys_role_permission (role_id, permission_id, create_by, update_by)
SELECT 5, p.id, 0, 0 FROM sys_permission p
WHERE p.id IN (2, 20, 21, 22, 23, 24);

-- ---------- 文章分类（三级树） ----------
INSERT INTO cms_category (id, category_name, parent_id, category_code, sort_no, icon, description, article_count, status, create_by, update_by) VALUES
(1,  '技术学院', 0, 'tech',       1, 'code',     '技术类内容总分类', 7, 1, 1, 1),
(2,  '前端开发', 1, 'frontend',   1, 'browser',  '前端框架与工程化', 2, 1, 1, 1),
(3,  '后端开发', 1, 'backend',    2, 'server',   '服务端开发实践',   3, 1, 1, 1),
(4,  '移动开发', 1, 'mobile',     3, 'mobile',   '移动端技术',       1, 1, 1, 1),
(5,  '数据库',   1, 'database',   4, 'database', '数据库设计与优化', 1, 1, 1, 1),
(6,  '产品运营', 0, 'product',    2, 'shopping', '产品与运营类内容', 3, 1, 1, 1),
(7,  '产品设计', 6, 'design',     1, 'edit',     '产品设计方法论',   1, 1, 1, 1),
(8,  '运营增长', 6, 'growth',     2, 'trending', '增长与数据运营',   2, 1, 1, 1),
(9,  '企业资讯', 0, 'news',       3, 'news',     '企业新闻与公告',   5, 1, 1, 1),
(10, '公司新闻', 9, 'company',    1, 'flag',     '公司动态',         2, 1, 1, 1),
(11, '行业动态', 9, 'industry',   2, 'line',     '行业观察',         2, 1, 1, 1),
(12, '通知公告', 9, 'notice',     3, 'bell',     '官方通知',         1, 1, 1, 1);

-- ---------- 文章（15 篇，覆盖全部状态） ----------
INSERT INTO cms_article (id, title, category_id, author_id, author_name, summary, content, cover_image, article_type, source, view_count, like_count, comment_count, favorite_count, is_top, is_recommend, status, audit_user_id, audit_time, audit_opinion, publish_time, off_time, create_time, create_by, update_by) VALUES
(1, 'Spring MVC 全注解整合实战详解', 3, 2, '李文编', '系统讲解基于 Java 配置类的 SSM 整合方式，替代传统 web.xml。', '本文从容器初始化器入手，依次讲解根容器与子容器的职责划分、组件扫描边界、数据源与事务配置，以及拦截器和消息转换器的注册方式，配合完整示例帮助读者掌握零 XML 配置。', '/static/images/cover1.jpg', 1, NULL, 2380, 126, 3, 58, 1, 1, 2, 3, '2026-09-12 10:20:00', '内容结构完整，示例可运行', '2026-09-12 11:00:00', NULL, '2026-09-10 09:00:00', 2, 3),
(2, 'MyBatis-Plus 条件构造器完全指南', 3, 2, '李文编', '梳理 LambdaQueryWrapper 的常用 API 与多条件动态拼装技巧。', '条件构造器是 MyBatis-Plus 最常用的能力之一。本文通过分页查询、模糊检索、区间过滤、嵌套条件等真实案例，演示如何写出类型安全且可维护的查询代码，并介绍排序字段白名单防注入的落地方式。', '/static/images/cover2.jpg', 1, NULL, 1860, 98, 2, 41, 0, 1, 2, 3, '2026-09-15 14:10:00', '案例丰富，审核通过', '2026-09-15 15:00:00', NULL, '2026-09-13 16:30:00', 2, 3),
(3, 'Vue3 组合式 API 项目落地经验', 2, 2, '李文编', '分享组合式 API 在中后台项目中的组织方式与复用模式。', '组合式 API 让逻辑复用变得灵活。本文对比选项式与组合式的差异，讲解响应式原理、生命周期钩子在 setup 中的映射，以及如何抽取通用的表格与表单逻辑。', '/static/images/cover3.jpg', 1, NULL, 1520, 76, 1, 33, 0, 0, 2, 3, '2026-09-18 09:30:00', NULL, '2026-09-18 10:00:00', NULL, '2026-09-16 11:00:00', 2, 3),
(4, 'MySQL 索引原理与慢查询优化', 5, 3, '王审核', '从 B+ 树结构出发讲解索引选型与执行计划分析。', '索引是数据库性能的关键。本文介绍聚簇索引与二级索引的区别、回表与覆盖索引的概念，结合 EXPLAIN 输出讲解如何识别全表扫描并进行 SQL 与索引优化。', '/static/images/cover4.jpg', 1, NULL, 3120, 188, 4, 92, 1, 1, 2, 3, '2026-09-20 13:40:00', '原理讲解清晰', '2026-09-20 14:30:00', NULL, '2026-09-18 20:00:00', 3, 3),
(5, '微服务架构演进与拆分方法论', 3, 2, '李文编', '回顾单体到微服务的演进路径，给出服务拆分的判断原则。', '微服务不是银弹。本文从业务边界、团队组织、数据一致性、运维成本四个维度分析架构演进的时机，介绍领域驱动设计在服务拆分中的指导作用以及常见的分布式事务方案。', '/static/images/cover5.jpg', 1, NULL, 980, 42, 0, 18, 0, 0, 2, 3, '2026-09-22 10:00:00', NULL, '2026-09-22 10:40:00', NULL, '2026-09-20 15:00:00', 2, 3),
(6, '产品经理需求文档写作规范', 7, 4, '张运营', '沉淀需求背景、目标、流程与验收标准的文档框架。', '高质量的需求文档是协作的基础。本文给出 PRD 的标准结构，说明如何定义用户故事、业务流程图、异常分支与验收标准，并提供常见的需求评审避坑清单。', '/static/images/cover6.jpg', 1, NULL, 760, 28, 1, 12, 0, 0, 2, 3, '2026-09-25 11:20:00', NULL, '2026-09-25 12:00:00', NULL, '2026-09-23 10:00:00', 4, 3),
(7, '数据驱动的用户增长实战', 8, 4, '张运营', '以 AARRR 模型为主线讲解增长指标体系与实验方法。', '增长需要可度量。本文依次拆解获客、激活、留存、收入、推荐五个阶段的核心指标，介绍 A/B 实验的设计原则与常见的数据陷阱，帮助团队建立持续试验的增长机制。', '/static/images/cover7.jpg', 1, NULL, 1120, 55, 2, 26, 0, 1, 2, 3, '2026-09-28 16:00:00', NULL, '2026-09-28 17:00:00', NULL, '2026-09-26 09:30:00', 4, 3),
(8, '公司季度技术大会圆满举办', 10, 4, '张运营', '回顾季度技术大会的主题分享与优秀项目表彰。', '本季度技术大会围绕架构升级、工程效能与 AI 应用三大主题展开，共收到内部分享提案三十余个，评选出六个优秀技术项目，现场讨论热烈，取得良好效果。', '/static/images/cover8.jpg', 1, NULL, 430, 12, 0, 5, 0, 0, 2, 3, '2026-10-08 09:00:00', NULL, '2026-10-08 10:00:00', NULL, '2026-10-06 14:00:00', 4, 3),
(9, '内容管理行业数字化趋势观察', 11, 3, '王审核', '分析内容管理平台在智能化与云原生方向的发展趋势。', '随着 AI 能力的普及，内容管理平台正在从单纯的采编工具向智能内容中台演进。本文结合公开报告与厂商动态，梳理智能审核、内容资产化、Headless CMS 等重点方向。', '/static/images/cover9.jpg', 1, NULL, 690, 24, 1, 9, 0, 0, 2, 3, '2026-10-10 15:30:00', NULL, '2026-10-10 16:30:00', NULL, '2026-10-08 11:00:00', 3, 3),
(10, '平台国庆假期服务安排通知', 12, 1, '系统管理员', '公布假期期间的客服值班与系统维护窗口安排。', '为保障假期平台稳定运行，团队制定了详细的值班与应急响应预案，常规业务办理时间调整为工作日十点至十六点，紧急故障可通过运维热线即时反馈。', '/static/images/cover10.jpg', 1, NULL, 520, 8, 0, 3, 0, 0, 2, 3, '2026-09-30 10:00:00', NULL, '2026-09-30 11:00:00', NULL, '2026-09-29 17:00:00', 1, 3),
(11, 'RESTful 接口设计规范（草稿）', 3, 2, '李文编', '整理 URI 命名、动词使用、状态码与版本管理的约定。', '草稿阶段：计划补充统一响应结构、分页参数约定、错误码字典与幂等性设计章节，提交审核前会再补充完整的接口示例。', NULL, 1, NULL, 0, 0, 0, 0, 0, 0, 0, NULL, NULL, NULL, NULL, NULL, '2026-10-12 10:00:00', 2, 2),
(12, '响应式布局在移动端的适配方案', 4, 2, '李文编', '总结媒体查询、弹性布局与视口设置的适配经验。', '待审核文章：系统介绍移动优先的设计思路，包括 rem 与 vw 单位选型、触屏交互注意事项以及常见安卓机型的兼容处理。', '/static/images/cover12.jpg', 1, NULL, 0, 0, 0, 0, 0, 0, 1, NULL, NULL, NULL, NULL, NULL, '2026-10-15 09:00:00', 2, 2),
(13, '全局异常处理与参数校验实践', 3, 2, '李文编', '讲解 RestControllerAdvice 与 JSR-303 的组合用法。', '审核驳回：示例中缺少对校验异常的字段级错误聚合，需要补充 MethodArgumentNotValidException 的处理细节并完善测试用例后重新提交。', NULL, 1, NULL, 0, 0, 0, 0, 0, 0, 3, 3, '2026-10-18 14:00:00', '请补充校验异常聚合与测试章节', NULL, NULL, '2026-10-16 10:00:00', 2, 3),
(14, '旧版富文本编辑器下线公告', 2, 4, '张运营', '说明旧编辑器停止维护的时间与内容迁移方案。', '旧版富文本编辑器将于下季度正式下线，平台已提供一键迁移工具将历史内容转换为新编辑器格式，请各站点在截止日期前完成验证，逾期将强制迁移。', '/static/images/cover14.jpg', 1, NULL, 310, 6, 0, 2, 0, 0, 4, 3, '2026-10-20 10:00:00', NULL, '2026-10-20 11:00:00', '2026-10-28 18:00:00', '2026-10-18 15:00:00', 4, 3),
(15, '内容审核流程优化方案（待提交）', 8, 2, '李文编', '拟引入分级审核与机审前置，缩短发布周期。', '初稿：针对当前人工审核瓶颈，设计机审加人审的分级流程，高风险内容进入人工队列，低风险内容自动放行，预计可缩短六成审核时长。', NULL, 1, NULL, 0, 0, 0, 0, 0, 0, 0, NULL, NULL, NULL, NULL, NULL, '2026-10-25 11:30:00', 2, 2);

-- ---------- 标签 ----------
INSERT INTO cms_tag (id, tag_name, tag_color, article_count, remark, create_by, update_by) VALUES
(1,  'Java',     '#e76f00', 4, '后端核心语言',     1, 1),
(2,  'Spring',   '#5ba83f', 3, '主流企业框架',     1, 1),
(3,  'MyBatis',  '#b03a2e', 2, '持久层框架',       1, 1),
(4,  'Vue',      '#2f8fce', 2, '前端框架',         1, 1),
(5,  'MySQL',    '#34699e', 2, '关系型数据库',     1, 1),
(6,  '微服务',   '#8e44ad', 1, '架构风格',         1, 1),
(7,  '架构设计', '#16a085', 3, '架构方法论',       1, 1),
(8,  '产品经理', '#d35400', 1, '产品岗位',         1, 1),
(9,  '数据分析', '#c0392b', 1, '数据运营方向',     1, 1),
(10, '云原生',   '#2c3e50', 1, '云原生技术体系',   1, 1);

-- ---------- 文章标签关联 ----------
INSERT INTO cms_article_tag (article_id, tag_id, create_by, update_by) VALUES(1, 1, 2, 2), (1, 2, 2, 2),
(2, 1, 2, 2), (2, 3, 2, 2),
(3, 4, 2, 2),
(4, 5, 2, 2), (4, 7, 2, 2),
(5, 6, 2, 2), (5, 7, 2, 2), (5, 2, 2, 2),
(6, 8, 4, 4),
(7, 9, 4, 4),
(8, 7, 4, 4),
(9, 7, 3, 3), (9, 10, 3, 3),
(11, 2, 2, 2),
(12, 4, 2, 2),
(13, 2, 2, 2), (13, 1, 2, 2),
(15, 9, 2, 2);

-- 冗余统计按实际数据重算：分类保存直属文章数（父分类的文章数在组装分类树时逐级累加），标签保存被引用次数
UPDATE cms_category c
SET article_count = (SELECT COUNT(1) FROM cms_article a WHERE a.category_id = c.id AND a.deleted = 0)
WHERE c.deleted = 0;
UPDATE cms_tag t
SET article_count = (SELECT COUNT(1) FROM cms_article_tag at2 WHERE at2.tag_id = t.id AND at2.deleted = 0)
WHERE t.deleted = 0;

-- ---------- 评论 ----------
INSERT INTO cms_comment (id, article_id, user_id, parent_id, reply_to_user_id, nickname, content, like_count, status, create_time, create_by, update_by) VALUES
(1, 1, 5, 0, NULL, '赵普通', '容器初始化部分讲得很清楚，照着配置一次跑通了。', 12, 1, '2026-09-13 09:00:00', 5, 3),
(2, 1, 2, 1, 5, '李文编', '感谢支持，后续会补充事务传播级别相关内容。', 6, 1, '2026-09-13 10:30:00', 2, 3),
(3, 1, 5, 2, 2, '赵普通', '期待更新，最好能加个完整的示例工程。', 3, 1, '2026-09-13 11:00:00', 5, 3),
(4, 2, 5, 0, NULL, '赵普通', '排序白名单防注入那一段很实用，已经用到项目里。', 8, 1, '2026-09-16 09:20:00', 5, 3),
(5, 2, 3, 0, NULL, '王审核', '补充一点，分页超大页长的上限保护也很重要。', 5, 1, '2026-09-16 14:00:00', 3, 3),
(6, 4, 2, 0, NULL, '李文编', '覆盖索引的案例很经典，慢查询优化思路清晰。', 10, 1, '2026-09-21 09:10:00', 2, 3),
(7, 4, 5, 6, 2, '赵普通', '请问联合索引的最左前缀能再展开讲讲吗？', 2, 1, '2026-09-21 10:00:00', 5, 3),
(8, 7, 5, 0, NULL, '赵普通', 'A/B 实验的样本量计算部分希望再详细些。', 1, 0, '2026-09-29 09:00:00', 5, 5),
(9, 9, 2, 0, NULL, '李文编', 'Headless CMS 的判断很到位，值得深入。', 4, 1, '2026-10-11 09:00:00', 2, 3),
(10, 3, 5, 0, NULL, '赵普通', '逻辑抽取那节解决了我项目里的复用难题。', 7, 1, '2026-09-19 09:00:00', 5, 3),
(11, 14, 5, 0, NULL, '赵普通', '迁移工具已经试用，整体平滑，个别表格样式需要微调。', 0, 2, '2026-10-21 10:00:00', 5, 3),
(12, 6, 5, 0, NULL, '赵普通', '验收标准模板直接拿去用了，非常规范。', 2, 1, '2026-09-26 09:00:00', 5, 3);

-- ---------- 附件 ----------
INSERT INTO cms_attachment (id, article_id, file_name, file_path, file_url, file_size, file_type, file_ext, mime_type, download_count, upload_user_id, create_time, create_by, update_by) VALUES
(1, 1, 'ssm-annotation-demo.zip', '/data/upload/2026/09/', '/static/files/ssm-annotation-demo.zip', 245760, 5, 'zip', 'application/zip', 36, 2, '2026-09-12 11:05:00', 2, 2),
(2, 1, 'config-class-diagram.png', '/data/upload/2026/09/', '/static/files/config-class-diagram.png', 102400, 1, 'png', 'image/png', 58, 2, '2026-09-12 11:06:00', 2, 2),
(3, 2, 'wrapper-cheatsheet.pdf', '/data/upload/2026/09/', '/static/files/wrapper-cheatsheet.pdf', 312000, 2, 'pdf', 'application/pdf', 72, 2, '2026-09-15 15:10:00', 2, 2),
(4, 4, 'explain-sample.sql', '/data/upload/2026/09/', '/static/files/explain-sample.sql', 8192, 2, 'sql', 'text/plain', 44, 3, '2026-09-20 14:40:00', 3, 3),
(5, 3, 'composable-template.vue', '/data/upload/2026/09/', '/static/files/composable-template.vue', 12288, 2, 'vue', 'text/plain', 31, 2, '2026-09-18 10:10:00', 2, 2),
(6, 5, 'microservice-arch.jpg', '/data/upload/2026/09/', '/static/files/microservice-arch.jpg', 204800, 1, 'jpg', 'image/jpeg', 26, 2, '2026-09-22 10:50:00', 2, 2),
(7, 7, 'aarrr-metrics.xlsx', '/data/upload/2026/09/', '/static/files/aarrr-metrics.xlsx', 98304, 2, 'xlsx', 'application/vnd.ms-excel', 65, 4, '2026-09-28 17:10:00', 4, 4),
(8, 9, 'cms-trend-report.pdf', '/data/upload/2026/10/', '/static/files/cms-trend-report.pdf', 520000, 2, 'pdf', 'application/pdf', 19, 3, '2026-10-10 16:40:00', 3, 3),
(9, 12, 'responsive-demo.html', '/data/upload/2026/10/', '/static/files/responsive-demo.html', 16384, 2, 'html', 'text/html', 12, 2, '2026-10-15 10:00:00', 2, 2),
(10, 14, 'migration-guide.docx', '/data/upload/2026/10/', '/static/files/migration-guide.docx', 156000, 2, 'docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 28, 4, '2026-10-20 11:10:00', 4, 4);

-- ---------- 客户（12 个，覆盖等级/来源/状态） ----------
INSERT INTO cms_customer (id, customer_name, customer_code, company_name, contact_person, phone, email, gender, level, source, status, industry, website, address, region, owner_user_id, deal_amount, deal_time, next_contact_time, credit_code, remark, create_time, create_by, update_by) VALUES
(1,  '北辰科技', 'KH20260001', '北辰信息技术有限公司', '刘经理', '13910000001', 'liu@beichen-tech.com',   1, 5, 1, 3, '软件与信息服务', 'https://www.beichen-tech.com',   '北京市海淀区中关村大街18号', '华北', 4, 286000.00, '2026-08-18 10:00:00', '2026-11-05 10:00:00', '91110108MA000001A1', '战略级客户，续约意向明确', '2026-06-05 09:00:00', 4, 4),
(2,  '云帆网络', 'KH20260002', '云帆网络科技有限公司', '陈总监', '13910000002', 'chen@yunfan-net.com',    2, 4, 2, 2, '互联网服务',     'https://www.yunfan-net.com',     '上海市浦东新区张江路66号',   '华东', 4, 128000.00, '2026-09-02 14:00:00', '2026-11-06 15:00:00', '91310115MA000002B2', '二期方案报价中',           '2026-06-12 10:30:00', 4, 4),
(3,  '弘毅制造', 'KH20260003', '弘毅智能制造股份有限公司', '周部长', '13910000003', 'zhou@hongyi-mfg.com', 1, 3, 4, 2, '装备制造',       'https://www.hongyi-mfg.com',     '苏州市工业园区现代大道88号', '华东', 4, 86000.00,  '2026-09-20 11:00:00', '2026-11-08 09:30:00', '91320594MA000003C3', '关注产线数据采集能力',     '2026-07-01 14:00:00', 4, 4),
(4,  '星禾传媒', 'KH20260004', '星禾文化传媒有限公司', '吴女士', '13910000004', 'wu@xinghe-media.com',   2, 3, 5, 3, '文化传媒',       'https://www.xinghe-media.com',   '广州市天河区珠江新城12号',   '华南', 2, 52000.00,  '2026-09-28 16:00:00', '2026-11-04 14:00:00', '91440106MA000004D4', '内容采购需求稳定',         '2026-07-08 11:00:00', 2, 2),
(5,  '泰岳能源', 'KH20260005', '泰岳新能源集团有限公司', '郑总',   '13910000005', 'zheng@taiyue-energy.com', 1, 4, 6, 2, '能源电力',     'https://www.taiyue-energy.com',  '成都市高新区天府大道200号', '西南', 4, 168000.00, '2026-10-08 10:30:00', '2026-11-10 10:00:00', '91510109MA000005E5', '展会获取，决策链较长',     '2026-07-15 09:30:00', 4, 4),
(6,  '青柠教育', 'KH20260006', '青柠在线教育科技有限公司', '孙老师', '13910000006', 'sun@qingning-edu.com', 2, 2, 3, 1, '在线教育',       'https://www.qingning-edu.com',   '杭州市西湖区文三路90号',     '华东', 2, 0.00,      NULL,                  '2026-11-07 11:00:00', '91330106MA000006F6', '电话咨询线索，待深度沟通', '2026-08-02 10:00:00', 2, 2),
(7,  '朗润医疗', 'KH20260007', '朗润医疗器械有限公司', '何主任', '13910000007', 'he@langrun-med.com',    1, 4, 4, 2, '医疗器械',       'https://www.langrun-med.com',    '南京市江宁区科学园路18号',   '华东', 4, 98000.00,  '2026-10-12 15:00:00', '2026-11-09 16:00:00', '91320115MA000007G7', '对数据合规要求高',         '2026-08-10 14:30:00', 4, 4),
(8,  '麦趣零售', 'KH20260008', '麦趣连锁零售有限公司', '林店长', '13910000008', 'lin@maiqu-retail.com',  2, 2, 2, 1, '批发零售',       'https://www.maiqu-retail.com',   '武汉市江汉区解放大道688号', '华中', 2, 0.00,      NULL,                  '2026-11-06 10:30:00', '91420103MA000008H8', '广告投放获取，预算有限',   '2026-08-18 09:00:00', 2, 2),
(9,  '恒信金服', 'KH20260009', '恒信金融信息服务有限公司', '高经理', '13910000009', 'gao@hengxin-fin.com', 1, 5, 1, 3, '金融服务',       'https://www.hengxin-fin.com',    '深圳市福田区福华一路6号',    '华南', 4, 320000.00, '2026-09-10 10:00:00', '2026-11-12 15:00:00', '91440304MA000009J9', '高价值客户，关注安全能力', '2026-08-22 11:30:00', 4, 4),
(10, '悦行出行', 'KH20260010', '悦行智慧出行有限公司', '马产品', '13910000010', 'ma@yuexing-trip.com',   1, 3, 5, 4, '智慧出行',       'https://www.yuexing-trip.com',   '重庆市渝北区金开大道100号', '西南', 2, 36000.00,  '2026-07-25 14:00:00', NULL,                  '91500112MA000010K0', '负责人变更后流失风险',     '2026-09-01 10:00:00', 2, 2),
(11, '智联农业', 'KH20260011', '智联农业科技有限公司', '罗场长', '13910000011', 'luo@zhilian-agri.com', 1, 2, 6, 1, '现代农业',       'https://www.zhilian-agri.com',   '西安市高新区锦业路16号',     '西北', 4, 0.00,      NULL,                  '2026-11-11 09:00:00', '91610116MA000011L1', '展会线索，试点需求明确',   '2026-09-10 14:00:00', 4, 4),
(12, '蓝海物流', 'KH20260012', '蓝海供应链管理有限公司', '许主管', '13910000012', 'xu@lanhai-log.com',  1, 3, 7, 4, '物流运输',       'https://www.lanhai-log.com',     '天津市滨海新区航运路8号',    '华北', 2, 18000.00,  '2026-06-20 10:00:00', NULL,                  '91120116MA000012M2', '长期无跟进，转入流失池',   '2026-05-18 09:30:00', 2, 2);

-- ---------- 跟进记录（15 条） ----------
INSERT INTO cms_contact_record (id, customer_id, contact_type, contact_time, contact_user_id, contact_person, contact_phone, title, content, next_plan, next_contact_time, location, result_status, create_time, create_by, update_by) VALUES
(1, 1, 3, '2026-10-28 10:00:00', 4, '刘经理', '13910000001', '续约需求现场沟通', '客户对全年服务整体满意，确认下年度续约预算已立项，要求补充新功能清单与报价。', '整理续约方案与增值功能清单', '2026-11-05 10:00:00', '客户北京总部会议室', 1, '2026-10-28 16:00:00', 4, 4),
(2, 2, 4, '2026-10-27 15:00:00', 4, '陈总监', '13910000002', '二期方案线上评审', '针对二期扩容方案进行线上评审，客户关注数据迁移与灰度发布，要求补充实施排期。', '输出实施排期与迁移预案', '2026-11-06 15:00:00', '线上会议', 1, '2026-10-27 18:00:00', 4, 4),
(3, 3, 1, '2026-10-26 09:30:00', 4, '周部长', '13910000003', '产线需求电话回访', '电话确认产线数据采集的设备型号与接口协议，客户计划先在一条产线试点。', '安排技术顾问现场勘测', '2026-11-08 09:30:00', NULL, 3, '2026-10-26 10:30:00', 4, 4),
(4, 4, 5, '2026-10-25 14:00:00', 2, '吴女士', '13910000004', '内容排期即时沟通', '确认四季度内容采购清单与交付节奏，客户新增两篇行业观察的约稿需求。', '安排作者对接约稿', '2026-11-04 14:00:00', NULL, 1, '2026-10-25 15:00:00', 2, 2),
(5, 5, 3, '2026-10-24 10:00:00', 4, '郑总',   '13910000005', '总部拜访与方案汇报', '客户内部决策链涉及信息部与采购部，本次完成方案汇报，对方要求提供同行案例。', '准备同行业参考案例', '2026-11-10 10:00:00', '成都客户总部', 1, '2026-10-24 16:00:00', 4, 4),
(6, 6, 1, '2026-10-23 11:00:00', 2, '孙老师', '13910000006', '需求摸底电话', '初步了解客户在线课程平台的内容管理痛点，预算尚未明确，需要进一步确认采购流程。', '发送产品资料并预约演示', '2026-11-07 11:00:00', NULL, 3, '2026-10-23 12:00:00', 2, 2),
(7, 7, 2, '2026-10-22 16:00:00', 4, '何主任', '13910000007', '合规能力邮件确认', '通过邮件确认数据权限与审计日志能力，客户合规部门要求补充等保相关说明。', '整理等保合规说明文档', '2026-11-09 16:00:00', NULL, 1, '2026-10-22 17:30:00', 4, 4),
(8, 8, 1, '2026-10-21 10:30:00', 2, '林店长', '13910000008', '预算沟通电话', '客户预算有限，对标准版价格敏感，沟通后考虑按门店数量分期采购。', '输出分期采购方案', '2026-11-06 10:30:00', NULL, 3, '2026-10-21 11:30:00', 2, 2),
(9, 9, 4, '2026-10-20 15:00:00', 4, '高经理', '13910000009', '安全方案线上研讨', '客户安全团队重点询问加密存储与接口鉴权，确认满足内部安全基线后进入合同流程。', '对接法务确认合同条款', '2026-11-12 15:00:00', '线上会议', 1, '2026-10-20 17:00:00', 4, 4),
(10, 10, 1, '2026-10-19 10:00:00', 2, '马产品', '13910000010', '客户关怀电话', '客户负责人近期变更，电话进行关系维护，对方表示新负责人到任后再评估合作。', '保持月度触达', NULL, NULL, 2, '2026-10-19 11:00:00', 2, 2),
(11, 11, 3, '2026-10-18 09:00:00', 4, '罗场长', '13910000011', '试点现场勘测', '现场确认试点基地网络条件与设备清单，客户希望两周内给出试点报价。', '输出试点报价单', '2026-11-11 09:00:00', '西安试点基地', 1, '2026-10-18 15:00:00', 4, 4),
(12, 1, 1, '2026-10-15 10:00:00', 4, '刘经理', '13910000001', '续约预算电话确认', '确认客户续约预算审批进度，预计月底前完成内部立项。', '准备续约商务文件', '2026-10-28 10:00:00', NULL, 1, '2026-10-15 11:00:00', 4, 4),
(13, 2, 2, '2026-10-12 10:00:00', 4, '陈总监', '13910000002', '需求清单邮件往返', '邮件确认二期需求清单，客户补充了报表导出与单点登录两项需求。', '更新方案工作量评估', '2026-10-27 15:00:00', NULL, 1, '2026-10-12 14:00:00', 4, 4),
(14, 12, 1, '2026-07-30 09:30:00', 2, '许主管', '13910000012', '最后一次跟进电话', '多次电话未接通，邮件亦无回复，客户业务调整，暂时冻结合作，转入流失观察。', '季度复盘时再评估', NULL, NULL, 2, '2026-07-30 10:30:00', 2, 2),
(15, 3, 4, '2026-10-16 14:00:00', 4, '周部长', '13910000003', '试点方案线上交流', '线上交流试点范围与验收标准，客户认可分步实施策略，要求输出项目计划表。', '编制项目计划与里程碑', '2026-10-26 09:30:00', '线上会议', 1, '2026-10-16 16:00:00', 4, 4);

-- ---------- 登录日志 ----------
INSERT INTO sys_login_log (username, login_ip, login_location, browser, os, status, message, login_time, create_by, update_by) VALUES
('admin',    '127.0.0.1',    '本地', 'Chrome 130',  'Linux',     0, '登录成功', '2026-10-30 08:30:12', 1, 1),
('editor',   '192.168.1.21', '内网', 'Chrome 130',  'Windows 11', 0, '登录成功', '2026-10-29 18:02:44', 2, 2),
('auditor',  '192.168.1.22', '内网', 'Edge 130',    'Windows 11', 0, '登录成功', '2026-10-30 09:15:03', 3, 3),
('operator', '192.168.1.23', '内网', 'Firefox 132', 'Windows 10', 0, '登录成功', '2026-10-30 09:02:55', 4, 4),
('editor',   '192.168.1.21', '内网', 'Chrome 130',  'Windows 11', 1, '密码错误', '2026-10-29 17:55:10', 2, 2),
('admin',    '127.0.0.1',    '本地', 'Chrome 130',  'Linux',     0, '登录成功', '2026-10-28 08:45:00', 1, 1),
('unknown',  '203.0.113.8',  '未知', 'Chrome 129',  'macOS',     1, '账号不存在', '2026-10-28 23:12:40', 0, 0),
('normal',   '192.168.1.55', '内网', 'Safari 17',   'iOS',       0, '登录成功', '2026-10-27 20:10:05', 5, 5);

-- ---------- 操作日志 ----------
INSERT INTO sys_operation_log (title, business_type, method, request_method, request_url, request_param, oper_ip, oper_user_id, oper_user_name, cost_time, status, create_time, create_by, update_by) VALUES
('用户管理', 1, 'com.cms.controller.UserController#create', 'POST', '/api/users', '[{"username":"demo","nickname":"演示账号"}]', '192.168.1.10', 1, 'admin', 42, 0, '2026-10-28 10:00:00', 1, 1),
('文章管理', 2, 'com.cms.controller.ArticleController#update', 'PUT', '/api/articles/13', '[{"id":13,"title":"全局异常处理与参数校验实践"}]', '192.168.1.21', 2, 'editor', 56, 0, '2026-10-28 11:20:00', 2, 2),
('文章审核', 6, 'com.cms.controller.ArticleController#audit', 'POST', '/api/articles/13/audit', '[{"auditResult":3,"opinion":"请补充校验异常聚合与测试章节"}]', '192.168.1.22', 3, 'auditor', 38, 0, '2026-10-18 14:00:00', 3, 3),
('客户管理', 9, 'com.cms.controller.CustomerController#assignOwner', 'POST', '/api/customers/10/owner', '[{"ownerUserId":2}]', '192.168.1.23', 4, 'operator', 30, 0, '2026-10-16 09:40:00', 4, 4),
('角色管理', 3, 'com.cms.controller.RoleController#remove', 'DELETE', '/api/roles/9', '[9]', '192.168.1.10', 1, 'admin', 28, 0, '2026-10-15 15:00:00', 1, 1),
('文章管理', 2, 'com.cms.controller.ArticleController#publish', 'POST', '/api/articles/batch-publish', '[{"ids":[1,2]}]', '192.168.1.21', 2, 'editor', 120, 1, '2026-10-12 16:00:00', 2, 2);
