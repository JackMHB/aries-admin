# Aries Admin

Aries Admin 是一套前后端分离的企业级后台管理系统脚手架，后端基于 **Java 21 + Spring Boot 3.5 + MyBatis-Plus + Sa-Token**，前端基于 **Vue 3 + Vite + TypeScript + Ant Design Vue**（SoybeanAdmin 体系，pnpm monorepo）。系统提供完整的 RBAC 权限、动态路由、等保三员管理、定时任务、日志审计、接口安全（RSA 请求加密 + AES-GCM 响应解密）等能力，适合作为中后台管理脚手架或业务系统底座。

---

## 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [默认账号](#默认账号)
- [配置说明](#配置说明)
- [安全机制](#安全机制)
- [接口文档](#接口文档)
- [开发指南](#开发指南)
- [部署说明](#部署说明)
- [数据库说明](#数据库说明)
- [常见问题](#常见问题)

---

## 功能特性

### 系统管理
- **用户管理** — 用户增删改查、角色/部门/岗位分配、密码重置、状态切换
- **角色管理** — 菜单权限、按钮权限、数据权限（部门范围）
- **菜单管理** — 动态路由、目录/菜单/按钮三级
- **部门管理** — 树形组织架构
- **岗位管理** — 岗位维护与用户关联
- **字典管理** — 字典类型 + 字典数据（`sys_dict_type` / `sys_dict_data`）
- **参数设置** — 键值型系统参数（`sys_config`）

### 系统运维
- **定时任务** — 任务调度，支持 Cron 表达式与执行日志（`sys_job` / `sys_job_log`）
- **操作日志** — AOP 记录增删改操作（`sys_oper_log`）
- **登录日志** — 登录成功/失败审计（`sys_logininfor`）
- **接口日志** — 全链路 API 请求记录（`sys_api_log`）
- **数据追踪** — 数据变更留痕（`sys_data_tracer`）
- **系统监控** — CPU、内存、磁盘、JVM 等服务器信息（OSHI）
- **连接池监控** — Druid 内置监控页
- **SQL 日志页** — 独立凭据保护，仅 dev 启用
- **帮助文档 / 通知公告** — `sys_help_doc`、`sys_notice` 全套（含目录、可见范围、浏览记录）

### 等保合规
- **三员管理（三权分立）** — 系统管理员 / 安全管理员 / 审计管理员分立，内置三员初始化段与角色（一人一员）
- **密码安全** — 密码修改留痕（`sys_password_log`）
- **配置热更新** — `sys_reload_item` 支持运行时刷新配置项

### 安全能力
- **Sa-Token** — Bearer Token，Redis 持久化，401 触发单飞续期重试
- **接口加密** — RSA 请求加密 + AES-GCM 响应解密，密钥经 `/api/v1/auth/crypto-key` 协商下发、仅存内存
- **统一响应契约** — `Result{code, success, msg, data, encrypted, timestamp}`，成功判定 `success === true`
- **按钮级权限** — 前端动态路由 + 后端接口权限校验
- **Actuator 基线** — 仅暴露 health/info/metrics，禁暴露 env/beans/heapdump

---

## 技术栈

### 后端（aries-server）

| 类别 | 技术 | 版本 |
|------|------|------|
| 基础框架 | Spring Boot | 3.5.16 |
| 语言 | Java | 21 LTS |
| ORM | MyBatis-Plus（boot3 starter + jsqlparser） | 3.5.9 |
| 权限认证 | Sa-Token + Redis | 1.42.0 |
| 数据库 | MySQL + Druid 连接池 | 8.0+ / 1.2.27 |
| 缓存 | Spring Data Redis | — |
| JSON | Fastjson2（HTTP 消息转换器） | 2.0.51 |
| 系统监控 | OSHI | 6.4.0 |
| 加密 | Hutool + BouncyCastle | 5.8.27 / 1.78.1 |
| API 文档 | Smart-Doc（Javadoc 驱动，编译期生成） | 3.1.2 |
| 工具库 | Hutool | — |

### 前端（aries-web）

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Vue | 3.5 |
| 构建 | Vite | 6.4 |
| 语言 | TypeScript | 5.7 |
| UI 组件 | Ant Design Vue | 4.2 |
| CSS | UnoCSS + Sass | — |
| 状态管理 | Pinia | 3.0 |
| 路由 | Vue Router | 4.5 |
| HTTP | Axios（`@sa/axios` 封装） | — |
| 包管理 | pnpm monorepo | ≥ 8 |

---

## 项目结构

```
aries-admin/
├── aries-server/                     # 后端 Spring Boot 服务
│   ├── src/main/java/com/aries/admin/
│   │   ├── AriesApplication.java     # 启动类
│   │   ├── common/                   # 公共 DTO、枚举、VO
│   │   ├── config/                   # 框架配置
│   │   ├── security/                 # 安全（认证、加解密、权限）
│   │   ├── job/                      # 定时任务
│   │   └── module/                   # 业务模块
│   │       ├── auth/                 # 认证登录
│   │       ├── base/                 # 路由、文件、缓存、SQL 日志
│   │       └── system/               # 系统管理（RBAC、日志、任务等）
│   ├── src/main/resources/
│   │   ├── application.yml           # 主配置（敏感项全部走环境变量）
│   │   └── mapper/                   # MyBatis XML
│   ├── smart-doc.json                # API 文档生成配置
│   └── pom.xml
│
├── aries-web/                        # 前端 Vue 3 管理端
│   ├── src/
│   │   ├── views/                    # 页面视图
│   │   │   ├── _builtin/             # 登录、403/404/500 等内置页
│   │   │   ├── home/                 # 首页
│   │   │   └── manage/               # 管理功能页
│   │   ├── api/                      # 按业务域封装 API
│   │   ├── router/                   # 路由守卫 + 动态路由注册
│   │   ├── store/                    # Pinia（auth/route/theme/app）
│   │   ├── utils/                    # api-encrypt.ts 等
│   │   ├── layouts/                  # 布局组件
│   │   └── locales/                  # 国际化
│   ├── packages/                     # pnpm 子包（axios、hooks、utils…）
│   ├── .env / .env.test / .env.prod  # 前端环境变量
│   └── vite.config.ts
│
├── sql/
│   └── aries-admin.sql               # 完整数据库初始化脚本
│
├── .env.example                      # 后端环境变量模板
└── README.md
```

---

## 环境要求

| 依赖 | 版本要求 |
|------|----------|
| JDK | 21 LTS |
| Maven | 3.8+ |
| Node.js | ≥ 18 |
| pnpm | ≥ 8 |
| MySQL | 8.0+ |
| Redis | 7.0+ |

---

## 快速开始

### 1. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS aries_admin DEFAULT CHARACTER SET utf8mb4;"

# 导入初始化脚本（含三员初始化段）
mysql -u root -p aries_admin < sql/aries-admin.sql
```

> 脚本内置演示账号 `admin`（BCrypt 密文），**部署前请登录后修改默认密码**。

### 2. 配置环境变量

```bash
cp .env.example .env    # 按需修改数据库 / Redis / 监控页凭据
```

### 3. 启动后端

```bash
cd aries-server
mvn spring-boot:run     # 默认端口 8080
```

### 4. 启动前端

```bash
cd aries-web
pnpm install            # 必须使用 pnpm
pnpm dev                # 端口 9527，代理到后端 8080
```

### 5. 访问系统

打开浏览器访问 [http://127.0.0.1:9527](http://127.0.0.1:9527)，使用默认账号登录（见下方）。

---

## 默认账号

| 项目 | 值 |
|------|-----|
| 用户名 | `admin` |
| Druid 监控页 | `.env` 中 `DRUID_USERNAME` / `DRUID_PASSWORD`（默认占位 `admin` / `changeme`，**必须修改**） |
| SQL 日志页 | `.env` 中 `SQL_LOG_USERNAME` / `SQL_LOG_PASSWORD`（仅 dev 启用） |

> 三员账号不在初始化脚本中预置：admin 登录后创建三员独立账号并分配对应角色（一人一员）。

---

## 配置说明

### 后端环境变量

参考根目录 `.env.example`：

```env
SERVER_PORT=8080

DB_HOST=localhost
DB_PORT=3306
DB_NAME=aries_admin
DB_USERNAME=root
DB_PASSWORD=admin

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
REDIS_DATABASE=10

# Druid 监控页（凭据必须修改）
DRUID_CONSOLE_ENABLED=true
DRUID_USERNAME=admin
DRUID_PASSWORD=changeme

# SQL 日志页（仅 dev 启用）
SQL_LOG_USERNAME=arieslog
SQL_LOG_PASSWORD=

# 微信小程序（预留）
WECHAT_MINI_APPID=
```

所有敏感项均有空默认值或占位值，无任何真实凭据入库。

### 前端环境变量

主要配置在 `aries-web/.env`（UTF-8 编码）：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `VITE_APP_TITLE` | aries-admin | 系统标题 |
| `VITE_SERVICE_BASE_URL` | `/proxy-default` | API 基础路径（开发代理到 8080） |
| `VITE_HTTP_PROXY` | `Y` | 开发代理开关 |
| `VITE_AUTH_ROUTE_MODE` | `dynamic` | 动态路由（后端菜单驱动） |
| `VITE_SERVICE_EXPIRED_TOKEN_CODES` | `401` | Token 过期触发单飞续期 |
| `VITE_STORAGE_PREFIX` | `aries-admin` | localStorage 前缀 |

生产构建使用 `aries-web/.env.prod`（禁 sourcemap、drop console）。

---

## 安全机制

### 接口加解密（RSA + AES-GCM）

- 前端：`aries-web/src/utils/api-encrypt.ts`，浏览器原生 `crypto.subtle`，无第三方加密依赖
- 密钥协商：登录后请求 `/api/v1/auth/crypto-key` 获取 RSA 公钥，密钥仅存内存
- 请求体 RSA 加密上行，响应体 AES-GCM 加密下行（`encrypted: true` + 密文字段）
- 后端解密/加密：`security` 模块统一处理，业务代码无感

### 动态路由

1. 登录后前端请求 `/api/v1/routes`
2. 后端根据用户角色返回可访问菜单
3. 前端动态注册路由并渲染侧边栏，页面目录与 `sys_menu.route_name` 一致

### Actuator 基线

仅暴露 `health` / `info` / `metrics`，禁暴露 `env` / `beans` / `heapdump`。

---

## 接口文档

Smart-Doc 基于 Javadoc 在编译期生成（输出 `aries-server/doc/`，不入库）：

```bash
cd aries-server
mvn compile smart-doc:html
```

---

## 开发指南

### 后端

```bash
cd aries-server

# 开发运行
mvn spring-boot:run

# 打包
mvn clean package -DskipTests
```

**新增模块建议：**
1. 在 `module/` 下按 `entity → mapper → service → controller` 分层创建
2. Mapper XML 放 `src/main/resources/mapper/`
3. 在 `sys_menu` 添加菜单与权限码
4. Javadoc 完整标注，Smart-Doc 自动生成接口文档

### 前端

```bash
cd aries-web

pnpm dev            # 开发（test 模式，端口 9527）
pnpm dev:prod       # 使用 prod 环境变量开发
pnpm build          # 生产构建 → dist/
pnpm build:test     # 测试环境构建
pnpm preview        # 预览构建结果
pnpm typecheck      # TypeScript 类型检查（基线见 docs/typecheck-baseline.md）
pnpm lint           # ESLint 修复
pnpm gen-route      # 根据 views 目录生成路由
```

**新增页面：**
1. 在 `src/views/manage/` 创建目录和 `index.vue`
2. 运行 `pnpm gen-route` 更新路由
3. 在后端 `sys_menu` 添加对应菜单记录（`route_name` 与目录一致）
4. API 定义放在 `src/api/`

**前端 monorepo 子包：**

| 包名 | 用途 |
|------|------|
| `@sa/axios` | HTTP 请求封装 |
| `@sa/hooks` | 通用 composables |
| `@sa/utils` | 工具函数 |
| `@sa/materials` | 布局、标签页等 UI 物料 |
| `@sa/color` | 主题色板 |
| `@sa/uno-preset` | UnoCSS 预设 |

---

## 部署说明

### 后端部署

```bash
cd aries-server
mvn clean package -DskipTests

# 生产环境：通过环境变量注入全部敏感配置
java -jar target/aries-server-*.jar
```

生产环境建议：
- 配置 `DB_*`、`REDIS_PASSWORD` 等环境变量
- 修改 Druid 监控页默认凭据（或直接 `DRUID_CONSOLE_ENABLED=false` 关闭）
- 确认 SQL 日志页仅 dev 启用
- 使用 Nginx 反向代理并配置 HTTPS

### 前端部署

```bash
cd aries-web

# 检查 .env.prod 中的 VITE_SERVICE_BASE_URL
pnpm build

# 将 dist/ 部署到 Nginx
```

Nginx 配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /var/www/aries-web/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 数据库说明

完整脚本：`sql/aries-admin.sql`（含等保三员初始化段）

### 系统表

| 表名 | 说明 |
|------|------|
| `sys_user` / `sys_role` / `sys_menu` | RBAC 核心 |
| `sys_dept` / `sys_post` | 部门 / 岗位 |
| `sys_user_role` / `sys_user_dept` / `sys_user_post` | 用户关联 |
| `sys_role_menu` / `sys_role_dept` | 角色关联 |
| `sys_config` | 系统参数 |
| `sys_dict_type` / `sys_dict_data` | 字典 |
| `sys_oper_log` / `sys_logininfor` / `sys_api_log` | 操作 / 登录 / 接口日志 |
| `sys_password_log` / `sys_data_tracer` | 密码留痕 / 数据变更追踪 |
| `sys_job` / `sys_job_log` | 定时任务 |
| `sys_oss` / `sys_oss_config` | 文件存储 |
| `sys_help_doc*` / `sys_notice*` | 帮助文档 / 通知公告 |
| `sys_serial_number` / `sys_serial_number_record` | 单据序列号 |
| `sys_heartbeat_record` / `sys_reload_item` | 心跳 / 配置热更新 |

---

## 常见问题

### 1. 接口返回加密数据无法解析

前端通过 `/api/v1/auth/crypto-key` 协商密钥后自动解密，正常无需手工处理。若失败，确认请求走了同一后端实例且登录态有效（密钥仅存内存，刷新页面会重新协商）。

### 2. 刷新页面后 404

动态路由模式下，前端路由守卫会在 Token 有效时重新拉取菜单并注册路由。若仍 404，检查 `sys_menu` 中对应菜单的 `route_name` 与前端 `src/views/` 目录是否一致。

### 3. Druid 监控页打不开或凭据错误

凭据来自 `.env` 中 `DRUID_USERNAME` / `DRUID_PASSWORD`。生产环境建议关闭：`DRUID_CONSOLE_ENABLED=false`。

### 4. 定时任务不执行

- 检查任务状态是否为「正常」
- 检查 Cron 表达式是否正确
- 查看 `sys_job_log` 中的执行记录
- 确认调用目标的 Bean 已在 Spring 容器中注册

### 5. 前端代理连接失败

确认后端已启动在 `8080` 端口。Vite 代理配置见 `aries-web/vite.config.ts`。

### 6. TypeScript 类型检查报错

项目存在类型检查基线（`aries-web/docs/typecheck-baseline.md`），对照基线确认是否为存量已知错误，新增代码不得引入新的类型错误。

---

## 致谢

- 前端基于 [SoybeanAdmin](https://github.com/soybeanjs/soybean-admin-antd) 模板定制

---

## License

MIT
