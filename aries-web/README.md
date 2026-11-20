# aries-web

aries-admin 前端（Vue 3 + Vite + TypeScript + Ant Design Vue，SoybeanAdmin 体系）。

## 技术栈

| 项 | 版本 |
|---|---|
| Vue | 3.5 |
| Vite | 6.4 |
| TypeScript | 5.7 |
| Ant Design Vue | 4.2 |
| Pinia / Vue Router | 3.0 / 4.5 |
| UnoCSS + SCSS | — |

## 快速开始

```bash
pnpm install        # 依赖安装（首次）
pnpm dev            # 开发模式（--mode test，http://127.0.0.1:9527，代理到后端 8080）
pnpm build          # 生产构建（--mode prod，产物 dist/）
pnpm typecheck      # 类型检查（基线见 docs/typecheck-baseline.md）
```

## 关键约定

- **接口前缀**：全部业务接口走 `/api/v1/...`（RESTful，规范见 `../wiki/SpringBoot项目通用规则.md`）
- **接口加密**：RSA 请求加密 + AES-GCM 响应解密（`src/utils/api-encrypt.ts`，浏览器原生 crypto.subtle，密钥经 `/api/v1/auth/crypto-key` 协商，仅存内存）
- **响应契约**：`Result{code, success, msg, data, encrypted, timestamp}`，成功判定 `success === true`
- **动态路由**：登录后由后端菜单驱动（`/api/v1/routes`），页面目录与 `sys_menu.route_name` 一致
- **环境变量**：`.env` / `.env.test` / `.env.prod`（UTF-8；生产禁 sourcemap、drop console）

## 目录

```
src/
├── api/            # 按业务域封装 API
├── views/          # 页面视图（manage/ 业务管理，_builtin/ 登录等内置页）
├── router/         # 路由守卫 + 动态路由注册
├── store/          # Pinia（auth/route/theme/app）
├── utils/          # 加密、存储、URL 解析
├── locales/        # i18n（zh-CN / en-US）
└── layouts/        # 布局
packages/           # @sa/axios、@sa/hooks 等内部子包
```

默认账号：`admin / 123456`（生产环境部署后立即修改）。
