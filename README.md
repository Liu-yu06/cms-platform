# cms-platform 企业级内容与客户关系管理平台

基于 **SSM（Spring + Spring MVC + MyBatis-Plus）全注解** 架构构建的企业级 Web 平台，
覆盖内容管理（CMS）与客户关系管理（CRM 业务子集）两大业务主线，采用 Maven 构建、
war 包部署、Tomcat 9 运行，数据库使用 MySQL 8.0。

---

## 一、项目简介

系统以标准化企业级分层架构开发，共设计 16 张数据表，通过用户、角色、权限三级
体系与多对多关联实现细粒度访问控制，围绕文章的采编、审核、发布、下架构建完整
生命周期，并扩展客户档案与跟进记录管理。所有接口遵循 RESTful 风格并返回统一
结构，配套前端管理页面、单元测试与完整文档。

### 核心能力

- 用户注册、登录、退出、角色分配与 AOP 细粒度权限校验，各角色只能打开其权限范围内的页面，越权地址返回 403 提示页；
- 多级树形分类的新增、编辑、排序、删除与启停，点击分类可查看其下的文章；
- 文章新增、编辑、批量发布下架、逻辑删除、分页与多条件模糊检索、审核流程；
- 文章修改后自动留存历史版本，支持版本预览与回滚；
- 登录连续失败自动锁定，操作日志与登录日志异步落库；
- 标签、楼中楼评论管理，点击标签可查看带有该标签的文章；
- 附件上传、详情查看与文件流下载，删除附件时同步清理物理文件；
- 分类与标签的文章数随文章增删改自动刷新；
- 客户建档、分配负责人、等级与状态流转、跟进记录；
- 操作日志、登录日志、全局异常、参数校验、数据安全防护；
- 仪表盘聚合统计与趋势分析。

---

## 二、技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 基础框架 | Spring / Spring MVC | 5.3.31 |
| 持久层 | MyBatis-Plus | 3.5.3.1 |
| 连接池 | Druid | 1.2.20 |
| 数据库 | MySQL | 8.0.x |
| JSON | Jackson | 2.15.3 |
| 校验 | Hibernate Validator | 6.2.5 |
| 日志 | Log4j | 1.2.17 |
| 测试 | JUnit | 4.13.2 |
| 容器 | Tomcat | 9.x |
| 构建 | Maven | 3.8.x，JDK 8 |

---

## 三、快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

### 2. 修改连接配置

编辑 `src/main/resources/jdbc.properties`，填写本地数据库账号口令。

### 3. 构建

```bash
mvn clean package
```

### 4. 部署运行

将 `target/cms-platform.war` 部署到 Tomcat 9 的 `webapps/`，启动后访问：

```
http://localhost:8080/cms-platform/pages/login.html
```

---

## 四、工程目录

```
cms-platform
├── pom.xml                 # Maven 配置（war）
├── sql/init.sql            # 建库建表与初始化数据
├── sql/update              # 已有库的增量升级脚本
├── docs                    # 文档集
└── src
    ├── main
    │   ├── java/com/cms
    │   │   ├── config      # 容器/MVC/MP/数据源/填充
    │   │   ├── common      # 统一返回、状态码、异常、枚举、工具
    │   │   ├── annotation  # 自定义注解
    │   │   ├── aspect      # 切面
    │   │   ├── interceptor # 拦截器
    │   │   ├── entity      # 实体
    │   │   ├── mapper      # 持久层
    │   │   ├── dto         # 入参
    │   │   ├── vo          # 出参
    │   │   ├── service     # 业务接口与实现
    │   │   └── controller  # 表现层
    │   ├── resources       # 配置与 Mapper XML
    │   └── webapp          # 前端页面与静态资源
    └── test                # 单元测试
```

---

## 五、文档索引

| 文档 | 内容 |
| --- | --- |
| docs/01-需求分析文档.md | 背景、角色、功能与非功能需求 |
| docs/02-架构设计文档.md | 分层、父子容器、关键机制、安全 |
| docs/03-数据库设计文档.md | E-R 图、表字段、索引与约束 |
| docs/04-接口文档.md | RESTful 接口清单与示例 |
| docs/05-结题报告.md | 选型、重难点、解决方案、AI 总结 |
| docs/06-部署说明.md | 环境、初始化、增量升级、部署与常见问题 |
| docs/07-测试报告.md | 单元测试汇总与接口功能测试记录 |
| sql/update/ | 已有库的增量升级脚本 |
| docs/CONTRACT.md | 统一开发契约 |

---

## 六、默认账号

| 账号 | 口令 | 角色 |
| --- | --- | --- |
| admin | admin123 | 超级管理员 |
| editor | editor123 | 内容编辑 |
| auditor | auditor123 | 审核专员 |
| operator | operator123 | 运营专员 |
| normal | normal123 | 普通用户 |

---

## 七、开发约定

1. 全注解配置，不使用 Lombok，显式编写 getter/setter；
2. 统一返回 `Result<T>`，分页使用 `PageResult<T>`；
3. 动态参数使用 `#{}`，排序字段与数据范围别名经白名单校验；
4. 主业务表继承 `BaseEntity`，逻辑删除与审计字段自动处理；
5. 横切能力通过注解 + 切面承载，业务代码保持纯净；
6. 命名规范、注释完整、分层清晰、职责单一。
