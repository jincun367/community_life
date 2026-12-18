# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概览

「社区生活圈」前后端分离项目：`system_back`（Spring Boot 3.4.5 / Java 21 / MyBatis 3.0.5 / MySQL `deal_system`）与 `system_vue3`（Vue 3 + Vite + Pinia + Vue Router + Axios，纯 JavaScript，无 UI 组件库）。功能模块：用户认证、生活集市（二手商品）、正义法庭（纠纷投票裁决）、社交圈（帖子/点赞/评论）、建议反馈（QQ SMTP 邮件）、导航栏配置。

## 常用命令

后端（在 `system_back/` 下，或使用 `-f system_back/pom.xml`）：
- 启动：`mvn spring-boot:run`（默认 8080 端口）
- 编译：`mvn compile`；打包：`mvn package`
- 无测试代码（`src/test` 不存在）；如新增测试：`mvn -Dtest=ClassName test`

前端（在 `system_vue3/` 下，Node ^20.19 || >=22.12）：
- 安装依赖：`npm install`
- 开发：`npm run dev`（固定 `127.0.0.1:5173`，Vite 未配置代理，直接请求 `http://localhost:8080`）
- 构建：`npm run build`；预览：`npm run preview`
- Lint：`npm run lint`（依次执行 oxlint + eslint，均带 `--fix`）

## 后端架构要点 (`system_back`)

- 分层：`controller` → `service` → `mapper`（`@Mapper` + 注解 SQL，无 XML）→ `entity`。包根为 `org.test.test1`。
- 数据库脚本：`src/main/resources/SQL/*.sql`（user / product / post / post_like / comment / dispute / vote），无迁移工具，需手动执行。
- 表命名：单数（`user`、`product`、`post` 等），注意 `user` 是 MySQL 保留字，SQL 中需反引号。无外键约束，仅普通索引与唯一索引（`user.uk_email`、`post_like.uk_post_user`、`vote.uk_dispute_user`）。
- 统一响应：`common.Result<T>` 固定 `{code, msg, data}`；`BusinessException` + `GlobalExceptionHandler`（仅拦截 controller 包）返回 `Result.fail`，但许多 Controller 仍自行 try-catch `RuntimeException`。
- 鉴权：`LoginInterceptor` 拦截 `/**`，放行见 `config/WebConfig`（登录/注册、`/suggestion/**`、`/uploads/**`、Swagger/Knife4j 文档路径）。请求头 `Authorization` 直接放 JWT 原文（不加 `Bearer `）。校验通过后把 `userId`、`username`、`role` 写入 request attribute，Controller 通过 `request.getAttribute("userId")` 取当前用户。JWT 由 `JwtUtil` 生成，有效期取 `jwt.expiration`（application.yml，24h）。
- 权限：角色 `user` / `admin`；删除商品、帖子、评论、纠纷时 Service 校验「admin 或本人」，否则抛异常。前端也按角色/归属隐藏删除按钮。
- 上传：`ProductService.saveImage` 校验扩展名（jpg/jpeg/png）、MIME、大小（100MB），UUID 重命名，保存到 `app.upload-dir`（默认 `~/deal_system_uploads/products`）。`WebConfig` 将 `/uploads/**` 同时映射到新目录和 `app.legacy-upload-dir`（`${user.dir}/uploads`，仓库根目录 `uploads/` 为历史图片）。
- 特色逻辑：
  - 正义法庭（`DisputeService`）：发布时设 `vote_deadline = now + 24h`；无定时任务，查询列表/详情时惰性检测过期并 `autoResolve` 统计 A/B 票数写入 `status=已裁决` 与 `result`（A获胜/B获胜/平局）。投票限制：不能投自己案件、一人一票（Service 检查 + `vote` 唯一索引）、截止/已裁决不可投。
  - 帖子点赞（`PostService` + `PostLikeMapper`）：`post_like` 表记录去重，`post.like_count` 用 SQL 原子 `+1` / `GREATEST(...-1, 0)`；列表 SQL LEFT JOIN `user` 带出作者信息并逐条填充 `liked`。
  - 评论（`CommentService`）：发布/删除时同步维护 `post.comment_count`。
- API 文档：Knife4j `4.5.0` + springdoc `2.8.5`，接口带 `@Tag`/`@Operation` 注解，文档路径 `/doc.html`、`/swagger-ui/**`、`/v3/api-docs/**`。
- 配置都在 `src/main/resources/application.yml`（含数据库账号、邮箱授权码、JWT secret，当前为本地开发明文配置）。

接口模块前缀：`/user`（login/register/info/update/password）、`/product`、`/post`（含 like/unlike）、`/comment`、`/dispute`（含 vote）、`/suggestion/send`、`/anime/list`。

## 前端架构要点 (`system_vue3/src`)

- 入口 `main.js` 注册 Pinia、Router、全局自定义指令 `v-lazy`（`directives/lazyLoad.js`，IntersectionObserver 图片懒加载）。
- 路由 `router/index.js`：`/`（带 `requiresAuth`，`Home.vue` 含 `NavBar` + 子路由）下挂 home / market / court / social / join / publish / user-center；`/login` 公开。`beforeEach` 基于 `localStorage.token` 守卫。
- 请求层 `API/request.js`：axios 实例 `baseURL: "http://localhost:8080"`，请求拦截注入 `Authorization: token`，响应拦截直接返回 `response.data`（即 `{code,msg,data}`），401 时清除 token 跳转 `/login`。
- 接口封装目录拼写为 `src/untils/`（不是 utils），按模块分文件：`UserRequest.js`、`ProductRequest.js`、`PostRequest.js`、`CommentRequest.js`、`DisputeRequest.js`、`AnimeRequest.js`、`SuggestionRequest.js`。新增接口请沿用该目录与命名。
- 状态 `stores/user.js`：token/username 持久化到 localStorage，`fetchUserInfo()` 拉取用户信息，`logout()` 清理。
- 页面在 `views/` 下按模块命名（如 `MarketSection.vue`、`CourtSection.vue`、`SocialSection.vue`）。深色主题，原生 CSS，无第三方 UI/图表库。

## 注意事项

- `project_resume.md` 是简历整理文档，其中的版本信息（如 Spring Boot 4.0.6 / Java 17 / 5MB 上传限制 / 无评论模块）已过时，以 `pom.xml` 和实际代码为准。
- `AGENTS.md` 为模板占位内容，其中的 Maven/just 命令描述并非本仓库实际配置。
- 后端 `@CrossOrigin(origins = "*")` 加在每个 Controller 上，新增 Controller 需保持一致（或后续统一在 WebConfig 配置 CORS）。
- 文件上传大小上限在 `application.yml`（multipart 100MB）和 `ProductService.MAX_FILE_SIZE` 两处同时控制，调整时两处都要改。
- 后端修改后注意与前端响应格式兼容：所有接口返回 `Result` 包装，前端统一判断 `res.code === 200`。
