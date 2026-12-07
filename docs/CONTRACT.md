# cms-platform 统一开发契约（CONTRACT）

> 本文件是所有开发分片必须严格遵守的统一规范，目的是保证各分片产出的代码
> 风格一致、命名对齐、可合并编译。任何分片不得修改本文件，不得越界创建文件。

## 1. 工程基本事实

- 工程名：`cms-platform`，根包：`com.cms`，打包方式：`war`，编译目标 1.8。
- 技术栈：Spring 5.3.31（context/webmvc/jdbc/aspects）、MyBatis-Plus 3.5.3.1、
  Druid 1.2.20、mysql-connector-j 8.0.33、jackson-databind 2.15.3、
  javax.servlet-api 4.0.1(provided)、hibernate-validator 6.2.5.Final、
  junit 4.13.2(test)、log4j 1.2.17。
- 全注解 SSM，无 web.xml，Tomcat 9 部署。
- **禁止使用 Lombok**：所有实体/DTO/VO 必须显式编写 getter/setter。
- 注释统一使用中文，类头必须有类职责说明与 `@author` 标记。
- 代码必须与实验指导书（emp-mis / com.lab.emp）逐字不同：包名、类名、
  方法实现、注释均需独立设计，仅保持技术栈版本一致。

## 2. 包结构与职责

```
com.cms
├── config          容器/MVC/MP/数据源/审计填充（已由基础层提供，禁止改动）
├── common          Result/ResultCode/PageResult/异常/枚举/工具（已由基础层提供，禁止改动）
├── annotation      自定义注解（已提供）
├── aspect          权限切面、操作日志切面（已提供）
├── interceptor     登录拦截器（已提供）
├── entity          实体类（各分片按表创建，文件名不得冲突）
├── mapper          Mapper 接口（各分片按表创建）
├── dto             数据传输对象（入参）
├── vo              视图对象（出参）
├── service         服务接口
│   └── impl        服务实现
└── controller      REST 控制器
```

资源目录：
- `src/main/resources/mapper/*.xml`：MyBatis XML 映射。
- `src/main/resources/jdbc.properties`、`log4j.properties`：已提供。
- 测试代码统一放 `src/test/java/com/cms/` 下与主代码对应的子包。

## 3. 实体编写规范

- 主业务表实体一律继承 `com.cms.entity.BaseEntity`（已含 id、createTime、
  updateTime、createBy、updateBy、deleted、status），子类只声明业务字段。
- 类上标注 `@TableName("物理表名")`，字段标注 `@TableField("物理列名")`。
- 关联表（无完整审计语义的）可不继承基类，显式声明所需字段与主键。
- 字段类型映射：BIGINT→Long，INT/TINYINT→Integer，VARCHAR/TEXT→String，
  DATETIME→java.util.Date，DECIMAL→java.math.BigDecimal。
- 实体字段命名为驼峰，与下划线列名通过 MyBatis 驼峰映射对应。

## 4. Mapper 与 XML 规范

- Mapper 接口继承 `com.baomidou.mybatisplus.core.mapper.BaseMapper<实体>`，
  需要 Service 批量能力时配合 IService 使用，不自行重复定义 BaseMapper 已有方法。
- XML 文件命名与 Mapper 接口同名（如 `SysUserMapper.xml`），
  `namespace` 必须是 Mapper 接口全限定名。
- `resultMap` 必须完整列出查询返回的物理列与属性映射；
  嵌套集合使用 `<collection>`，嵌套对象使用 `<association>`。
- 所有参数值使用 `#{}` 占位，禁止 `${}` 拼接用户输入；
  仅排序白名单场景由服务端校验后使用，且来源只能是白名单常量。
- 文章列表等多关联场景必须用 XML JOIN + 嵌套结果一次查出，禁止循环单查（N+1）。

## 5. DTO / VO 规范

- DTO 用于入参，按场景拆分，命名后缀固定：
  - 新增：`XxxCreateDTO`；修改：`XxxUpdateDTO`；条件查询：`XxxQueryDTO`；
    批量操作：`XxxBatchDTO`；其他动作用语义命名（如 `ArticleAuditDTO`）。
- DTO 上使用 JSR-303 注解：`@NotBlank`、`@NotNull`、`@Size`、`@Min`、
  `@Max`、`@Email`、`@Pattern`，并在 `message` 中写中文校验提示。
- VO 用于出参，命名后缀固定：列表/详情 `XxxVO`、树形 `XxxTreeVO`、
  选项 `XxxOptionVO`、统计 `XxxStatVO`。
- DTO/VO 均显式 getter/setter，实现 `Serializable`，含 `serialVersionUID`。
- 实体与 VO 转换使用 `com.cms.common.utils.JsonUtils#convertValue` 或手工映射，
  禁止把含密码、盐值的实体直接返回前端。

## 6. Service 规范

- 接口命名 `XxxService`，继承 `IService<实体>`；
  实现命名 `XxxServiceImpl`，继承 `ServiceImpl<Mapper, 实体>` 并实现接口。
- 写操作方法标注 `@Transactional(rollbackFor = Exception.class)`；
  只读查询可标注 `@Transactional(readOnly = true)`。
- 业务规则失败统一抛 `com.cms.common.BusinessException`，携带 `ResultCode`；
  基础设施故障抛 `SystemException`，禁止返回 null 表示失败。
- 分页使用 `PageUtils.buildPage(...)` 构建 MP `Page`；
  排序使用 `SortUtils.resolve(...)` 做白名单校验。
- 批量写入优先使用 IService 的 `saveBatch` / `updateBatchById`。

## 7. Controller 规范

- 类上标注 `@RestController`、`@RequestMapping("/api/xxx")`。
- 全部返回 `com.cms.common.Result<T>`，分页返回 `Result<PageResult<T>>`。
- 写操作方法标注 `@Log(title="...", businessType=...)`；
  需要权限的方法标注 `@RequiresPermission("模块:资源:动作")`，
  角色限制标注 `@RequiresRoles`。
- 路径风格 RESTful：资源名复数、层级表达从属关系；
  动作用 POST 子路径（如 `/api/articles/{id}/audit`）。
- 入参实体使用 `@Valid` 触发校验；`@PathVariable` 用于资源 ID。
- 每个写操作方法必须在方法内调用 Service 并包装 Result，不写业务逻辑。

## 8. 统一 REST 路径与权限标识（必须严格一致）

### 8.1 认证（AuthController，无权限注解）
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /api/auth/login | 登录 |
| POST | /api/auth/register | 注册 |
| POST | /api/auth/logout | 退出 |
| GET | /api/auth/info | 当前登录人信息（含角色/权限/路由） |
| PUT | /api/auth/password | 修改本人密码 |
| GET | /api/auth/captcha | 登录验证码（图形码可简化为算术码） |

### 8.2 用户 UserController（权限前缀 system:user）
`GET /api/users`（分页，system:user:list）、`GET /api/users/{id}`、
`POST /api/users`（system:user:add）、`PUT /api/users`（system:user:edit）、
`DELETE /api/users/{id}`（system:user:delete）、
`DELETE /api/users/batch`（system:user:delete）、
`PUT /api/users/{id}/status`（system:user:edit）、
`POST /api/users/{id}/reset-password`（system:user:reset）、
`PUT /api/users/{id}/roles`（system:user:grant）、
`GET /api/users/options`、`GET /api/users/profile`、`PUT /api/users/profile`。

### 8.3 角色 RoleController（前缀 system:role）
`GET /api/roles`（list）、`GET /api/roles/{id}`、`POST /api/roles`（add）、
`PUT /api/roles`（edit）、`DELETE /api/roles/{id}`（delete）、
`DELETE /api/roles/batch`（delete）、`PUT /api/roles/{id}/status`（edit）、
`PUT /api/roles/{id}/permissions`（system:role:grant）、
`GET /api/roles/options`。

### 8.4 权限 PermissionController（前缀 system:permission）
`GET /api/permissions/tree`（list）、`GET /api/permissions`（list）、
`GET /api/permissions/{id}`、`POST /api/permissions`（add）、
`PUT /api/permissions`（edit）、`DELETE /api/permissions/{id}`（delete）、
`GET /api/permissions/routers`（登录后动态路由）。

### 8.5 登录日志 LoginLogController（前缀 monitor:loginlog）
`GET /api/login-logs`（list）、`DELETE /api/login-logs/{id}`（delete）、
`DELETE /api/login-logs/batch`（delete）、`DELETE /api/login-logs/clean`（delete）。

### 8.6 文章 ArticleController（前缀 content:article）
`GET /api/articles`（list）、`GET /api/articles/{id}`、
`POST /api/articles`（add）、`PUT /api/articles`（edit）、
`DELETE /api/articles/{id}`（delete）、`DELETE /api/articles/batch`（delete）、
`POST /api/articles/batch-publish`（content:article:publish）、
`POST /api/articles/batch-offline`（content:article:offline）、
`POST /api/articles/{id}/submit`（edit，提交审核）、
`POST /api/articles/{id}/audit`（content:article:audit，审核通过/驳回）、
`PUT /api/articles/{id}/top`（edit）、`GET /api/articles/options`。

### 8.7 分类 CategoryController（前缀 content:category）
`GET /api/categories/tree`（list）、`GET /api/categories`（list）、
`GET /api/categories/{id}`、`POST /api/categories`（add）、
`PUT /api/categories`（edit）、`DELETE /api/categories/{id}`（delete）、
`PUT /api/categories/{id}/status`（edit）。

### 8.8 标签 TagController（前缀 content:tag，沿用 content:tag:list 等标识）
`GET /api/tags`、`GET /api/tags/{id}`、`POST /api/tags`、`PUT /api/tags`、
`DELETE /api/tags/{id}`、`DELETE /api/tags/batch`。

### 8.9 评论 CommentController（前缀 content:comment）
`GET /api/comments`（list）、`GET /api/comments/{id}`、
`POST /api/comments`（前台发表，无权限注解但需登录）、
`POST /api/comments/{id}/audit`（content:comment:audit）、
`DELETE /api/comments/{id}`（content:comment:delete）、
`DELETE /api/comments/batch`（content:comment:delete）。

### 8.10 附件 AttachmentController（前缀 content:attachment）
`GET /api/attachments`（list）、`GET /api/attachments/{id}`、
`POST /api/attachments/upload`（登录即可）、
`PUT /api/attachments/{id}/download`（登录即可，仅计数）、
`GET /api/attachments/{id}/file`（登录即可，文件流下载）、`DELETE /api/attachments/{id}`。
文件流接口返回 `ResponseEntity<byte[]>`，不经过 `Result` 包装；上传与下载参数中的
二进制内容由日志切面净化后再记录。

### 8.11 客户 CustomerController（前缀 customer:customer）
`GET /api/customers`（list）、`GET /api/customers/{id}`、
`POST /api/customers`（add）、`PUT /api/customers`（edit）、
`DELETE /api/customers/{id}`（delete）、`DELETE /api/customers/batch`（delete）、
`POST /api/customers/{id}/owner`（customer:customer:assign）、
`PUT /api/customers/{id}/status`（edit）、
`PUT /api/customers/{id}/level`（edit）、
`GET /api/customers/options`、`GET /api/customers/statistics`（list）。

### 8.12 跟进记录 ContactRecordController（前缀 customer:record）
`GET /api/contact-records`（list）、`GET /api/contact-records/{id}`、
`POST /api/contact-records`（customer:record:add）、
`DELETE /api/contact-records/{id}`（customer:record:delete）、
`DELETE /api/contact-records/batch`（customer:record:delete）。

### 8.13 操作日志 OperationLogController（前缀 monitor:operlog）
`GET /api/operation-logs`（list）、`DELETE /api/operation-logs/{id}`（delete）、
`DELETE /api/operation-logs/batch`（delete）、
`DELETE /api/operation-logs/clean`（delete）。

### 8.14 仪表盘 DashboardController（权限 monitor:dashboard:list）
`GET /api/dashboard/summary`、`GET /api/dashboard/article-status`、
`GET /api/dashboard/category-articles`、`GET /api/dashboard/customer-level`、
`GET /api/dashboard/trend`、`GET /api/dashboard/recent-articles`、
`GET /api/dashboard/recent-logs`。

## 9. 测试规范

- 使用 JUnit 4：`@Before`、`@Test`、`@After`，断言使用 `org.junit.Assert`。
- 不依赖数据库的纯逻辑测试（工具类、枚举、DTO 校验、树构建等）必须可独立运行；
  需要 Spring 容器的测试标注 `@RunWith(SpringJUnit4ClassRunner.class)` 与
  `@ContextConfiguration`，并在交付说明中注明需容器环境。
- 每个分片至少覆盖：工具/枚举方法、Service 规则分支（含异常分支）、
  Controller 路径与权限注解存在性，测试方法数量不少于 25 个。

## 10. 分片边界与行数要求

| 分片 | 拥有的表 | 产出下限（含 java/xml/test，wc -l） |
| --- | --- | --- |
| 权限域 | sys_user、sys_role、sys_permission、sys_user_role、sys_role_permission、sys_login_log | 9000 行 |
| 内容域 | cms_category、cms_article、cms_tag、cms_article_tag、cms_comment、cms_attachment | 10000 行 |
| 客户运维域 | cms_customer、cms_contact_record、sys_operation_log 查询、dashboard 统计 | 9000 行 |

- 各分片只允许创建自己拥有的表对应的文件；基础层文件（config/common/
  annotation/aspect/interceptor/BaseEntity/OperationLog/OperationLogMapper/
  pom/资源配置）禁止修改。
- 行数必须来自有业务意义的真实代码：真实字段、方法、规则分支、注释、测试；
  严禁连续空行、无意义重复、空壳方法凑数。
- 完成后自行执行：文件清单核对、XML 合法性、package 与目录一致性、
  括号配对、import 自洽性检查，并在返回结果中列出本分片全部文件与行数。

## 11. 数据安全红线

- 任何场景禁止明文存储或返回用户密码；注册与重置密码必须使用
  `Md5Utils.generateSalt()` 生成独立盐值并 `Md5Utils.encrypt(...)` 存储。
- 数据库口令只允许出现在 `jdbc.properties`，Java 代码中禁止硬编码。
- 列表与日志中手机号、邮箱等敏感信息使用 `MaskUtils` 脱敏。
- 排序字段必须经 `SortUtils` 白名单校验，防注入。
