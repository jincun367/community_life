# 社区生活圈 - 简历项目经历整理

> 基于项目真实代码生成，2026-09-12

---

## 【一、项目信息采集表】

### 1. 项目名称、一句话定位、面向用户、解决的核心问题

| 项目 | 内容 | 来源 |
|------|------|------|
| **项目名称** | 社区生活圈（deal_system） | application.yml 数据库名 + 各模块分析.md |
| **一句话定位** | 面向校园社区的一站式生活服务平台，集成二手交易、社区论坛、纠纷仲裁三大核心场景 | 代码中各模块功能归纳 |
| **面向用户** | 校园学生/社区居民 | 各模块分析.md 描述 |
| **解决的核心问题** | 线下交易信息分散、社区纠纷缺乏公开裁决渠道、生活资讯缺乏集中分享平台 | 各模块功能分析 |

### 2. 开发周期、是否上线、部署环境

| 项目 | 内容 | 来源 |
|------|------|------|
| 开发周期 | **代码中未体现，需用户补充** | - |
| 是否上线 | **代码中未体现（无 Dockerfile/Nginx/CI/CD）** | 目录结构扫描 |
| 部署环境 | **本地开发环境（MySQL localhost:3306、前端 127.0.0.1:5173、后端默认 8080）** | application.yml + vite.config.js |

### 3. 技术栈

#### 前端

| 分类 | 技术 | 版本 | 来源 |
|------|------|------|------|
| 框架 | Vue 3 | ^3.5.32 | package.json |
| 语言 | JavaScript（无 TS） | - | package.json 无 typescript |
| 状态管理 | Pinia | ^3.0.4 | package.json |
| 路由 | Vue Router | ^5.0.4 | package.json |
| 请求库 | Axios | ^1.17.0 | package.json |
| 构建工具 | Vite | ^8.0.8 | package.json |
| UI 库 | 无独立 UI 库（原生 CSS + Grid/Flex 布局） | - | 无 element-plus/antd 等依赖 |
| 代码规范 | ESLint + oxlint | ^10.2.1 / ~1.60.0 | package.json |
| 可视化 | 无图表库 | - | 无 echarts/chart.js 依赖 |
| 其他 | IntersectionObserver（图片懒加载自定义指令） | 原生 API | directives/lazyLoad.js |

#### 后端

| 分类 | 技术 | 版本 | 来源 |
|------|------|------|------|
| 语言 | Java | 17 | pom.xml |
| 框架 | Spring Boot | 4.0.6 | pom.xml（⚠️ 版本号非常新，实际可能是 3.x，请用户确认） |
| ORM | MyBatis（注解方式，无 XML Mapper） | 4.0.1 | pom.xml |
| 鉴权 | JJWT（无状态 JWT） | 0.12.6 | pom.xml + JwtUtil.java |
| 参数校验 | spring-boot-starter-validation | - | pom.xml |
| 日志 | 无独立日志配置（默认 Spring Boot Logback） | - | 无 logback-spring.xml |
| 异常处理 | 无全局异常处理器（各 Controller 自行 try-catch） | - | 无 @ControllerAdvice |
| 定时任务 | 无 | - | 无 @Scheduled 代码 |
| 工具 | Lombok | - | pom.xml |
| API 文档 | Knife4j + springdoc-openapi | 4.5.0 / 3.0.2 | pom.xml |
| 邮件 | spring-boot-starter-mail（QQ SMTP） | - | pom.xml + SuggestionController.java |

#### 数据库

| 分类 | 技术 | 来源 |
|------|------|------|
| 类型 | MySQL | application.yml |
| 版本 | **代码中未体现** | - |
| 核心表 | user / product / post / dispute / vote（5 张表） | SQL 文件 |
| 表关系 | product.seller_id -> user.id、post.author_id -> user.id、dispute.creator_id -> user.id、vote.dispute_id -> dispute.id + vote.user_id -> user.id | SQL 外键定义 |
| 索引 | user.email 唯一索引、vote(dispute_id, user_id) 联合唯一索引 | SQL 文件 |
| 事务 | **代码中未显式配置** | - |
| 慢查询优化 | **代码中未体现** | - |

#### 中间件/第三方

| 项目 | 是否使用 | 来源 |
|------|---------|------|
| Redis | ❌ 未使用 | 无依赖 |
| MQ | ❌ 未使用 | 无依赖 |
| WebSocket | ❌ 未使用 | 无依赖 |
| 对象存储 | ❌ 未使用（本地文件系统存储图片） | ProductService.java |
| 支付 | ❌ 未使用 | - |
| 地图 | ❌ 未使用 | - |
| AI | ❌ 未使用 | - |
| 邮件服务 | ✅ QQ SMTP | SuggestionController.java |

#### 部署运维

| 项目 | 是否使用 | 来源 |
|------|---------|------|
| Docker | ❌ 无 Dockerfile | 目录扫描 |
| Nginx | ❌ 未使用 | - |
| Linux | ❌ 未体现 | - |
| CI/CD | ❌ 未使用 | 无 Jenkins/GitLab CI 配置 |
| 云服务 | ❌ 未体现 | - |

### 4. 系统架构

| 项目 | 内容 |
|------|------|
| 分层 | Controller -> Service -> Mapper -> Entity（标准 MVC 四层分离） |
| 模块划分 | 用户认证 / 二手交易（生活集市）/ 社区论坛（社交圈）/ 纠纷仲裁（正义法庭）/ 建议反馈 / 导航栏配置 |
| API 风格 | RESTful 风格，统一返回 {code, msg, data} 格式 |
| 前后端交互 | Axios + JSON，前端拦截器自动注入 token，后端拦截器统一鉴权 |
| 鉴权模型 | JWT 无状态认证，LoginInterceptor 拦截所有请求（排除登录/注册/建议/静态资源/Swagger），角色分 user 和 admin 两级，删除操作双重权限校验（前端按钮隐藏 + 后端角色判断） |

### 5. 数据库设计

| 表名 | 核心字段 | 索引/关系 | 特殊设计 |
|------|---------|----------|---------|
| user | id, username, email(唯一), password, avatar, phone, bio, create_time, role | UNIQUE KEY uk_email(email) | role 字段区分 user/admin |
| product | id, title, description, price(DECIMAL), category, image_url, seller_id, status, contact_type, contact_value, created_at | FK -> user.id | 软删除（status 字段）、contact_type/value 隐私设计、Decimal 精确价格 |
| post | id, title, content, category, author_id, like_count, comment_count, status, created_at | FK -> user.id | 联查 LEFT JOIN 获取作者信息、原子操作 like_count ±1 |
| dispute | id, title, description, option_a, option_b, creator_id, status, vote_deadline, result, created_at | FK -> user.id | vote_deadline 24 小时自动截止 |
| vote | id, dispute_id, user_id, choice(A/B), created_at | UNIQUE KEY uk_dispute_user(dispute_id, user_id)、FK -> dispute/user | 联合唯一索引保证一人一票 |

### 6. 核心功能模块

**模块1：用户认证与权限控制**

- 功能：邮箱密码登录注册、JWT Token 鉴权、路由守卫、角色权限
- 技术实现：JJWT 生成含 userId/username/role 的 Token（24 小时过期），LoginInterceptor 统一拦截验证，前端 Axios 请求/响应拦截器 + Vue Router beforeEach 双重守卫
- 我的工作：全栈实现（JwtUtil 工具类 + 拦截器 + Pinia 用户 Store + 路由守卫）

**模块2：生活集市（二手交易）**

- 功能：商品发布（含图片上传）、列表展示、分类搜索、联系方式隐私保护、软删除
- 技术实现：MultipartFile 上传 + UUID 防冲突 + 大小/MIME/后缀三重校验（5MB + jpg/png），联系方式点击展开保护隐私，ProductMapper 注解式 SQL，BigDecimal 精确价格
- 我的工作：全栈实现（ProductService 图片安全校验 + ProductController + MarketSection 搜索/筛选/骨架屏/懒加载）

**模块3：正义法庭（纠纷仲裁）⭐ 项目亮点**

- 功能：发布纠纷（双选项）、24 小时公开投票、自动裁决、实时票数统计、倒计时展示、投票进度条可视化
- 技术实现：发布时设置 vote_deadline = now + 24h，查询时自动检测过期触发 autoResolve 裁决（A胜/B胜/平局），Vote 表联合唯一索引保证一人一票，不可给自己投票，前端动态倒计时组件
- 我的工作：全栈实现（DisputeService 自动裁决逻辑 + VoteMapper 统计查询 + CourtSection 倒计时/进度条）

**模块4：社交圈（社区论坛）**

- 功能：帖子发布/列表/详情、分类筛选（6 个预定义分类）、点赞/取消（原子操作）、乐观更新、相对时间格式化
- 技术实现：PostMapper LEFT JOIN user 联查作者信息避免 N+1，点赞用 like_count = like_count ± 1 + GREATEST(..., 0) 防负，Service 层预校验分类合法性
- 我的工作：全栈实现（PostService + PostMapper 联查 SQL + SocialSection 乐观更新/相对时间）

**模块5：建议反馈**

- 功能：用户提交建议，邮件发送到开发者
- 技术实现：JavaMailSender + QQ SMTP 465 端口，@Value 注入配置，前端富文本编辑器（原生 document.execCommand 零依赖）
- 我的工作：全栈实现

### 7. 技术难点与解决方案

| # | 问题 | 方案 | 结果 | 来源 |
|---|------|------|------|------|
| 1 | 正义法庭投票如何自动截止并裁决？（无定时任务） | 采用"查询触发 + 惰性裁决"模式：Service 层每次查询列表/详情时，遍历检测 vote_deadline < now() 且状态仍为"投票中"的案件，自动统计票数更新为"已裁决" | 无需引入 @Scheduled/Redis/消息队列，纯业务逻辑实现自动裁决，方案简洁可维护 | DisputeService.java:34-56 autoResolveIfExpired() |
| 2 | 图片上传安全防护（防止恶意文件上传） | 三重校验：文件扩展名白名单（.jpg/.jpeg/.png）、MIME 类型校验（image/jpeg, image/png）、文件大小限制（5MB），再用 UUID 重命名防止文件名冲突和路径攻击 | 保障了文件上传接口安全性，避免 WebShell 注入风险 | ProductService.java:62-96 |
| 3 | 点赞如何保证数据一致性？ | 使用数据库原子操作 UPDATE SET like_count = like_count + 1 / GREATEST(like_count - 1, 0) 防止并发点赞导致数据丢失，并防负数 | 避免了先查后改的竞态条件问题 | PostMapper.java:40-44 |
| 4 | 前端性能优化：商品列表图片加载 | 自定义 Vue3 指令 v-lazy，使用 IntersectionObserver 实现图片懒加载，设置 100px rootMargin 预加载提升体验，配合骨架屏做加载占位 | 减少首屏请求数量，降低白屏等待时间 | directives/lazyLoad.js + MarketSection.vue |
| 5 | 多角色权限控制（普通用户/管理员） | JWT Token 中携带 role 字段，拦截器统一解析存入 request attribute；所有删除操作 Service 层校验：admin 可删任意，普通用户只能删自己的；前端根据 role 控制按钮显隐 | 前后端双重校验，权限粒度统一，代码可复用 | JwtUtil -> LoginInterceptor -> 各 Service 删除方法 |

### 8. 量化成果

| 指标 | 数值 | 来源 |
|------|------|------|
| 接口数量 | **代码中未统计，需用户补充** | - |
| 数据库表数 | 5 张（user/product/post/dispute/vote） | SQL 文件 |
| 代码文件数 | 后端 14 个 Java 文件 + 前端 20+ 个 Vue/JS 文件 | 目录扫描 |
| 响应时间 | **代码中未体现** | - |
| 并发量 | **代码中未体现** | - |
| 用户数 | **代码中未体现** | - |
| 测试覆盖率 | **无测试文件**（pom 有 test 依赖但无 src/test 代码） | 目录扫描 |
| 构建时间 | **代码中未体现** | - |
| 模块数量 | 6 个功能模块 | 代码结构 |

### 9. 简历关键词（15 个）

Vue3、Spring Boot、MyBatis、MySQL、JWT、Pinia、Axios、Vite、RESTful API、自定义指令、懒加载、IntersectionObserver、Knife4j/Swagger、权限拦截器、SMTP 邮件服务

### 10. 真实性标注

| 类别 | 项目 | 状态 |
|------|------|------|
| ✅ 来自代码 | 所有技术栈版本号、数据库表结构、MVC 分层、JWT 实现、图片上传校验、自动裁决机制、前端懒加载指令、路由守卫、拦截器鉴权、联查 SQL、原子操作点赞 | 代码真实可见 |
| ⚠️ 代码中未体现，需用户补充 | 开发周期、是否上线/部署环境、用户量/并发/响应时间等量化数据、接口总数、数据库版本号、Spring Boot 版本确认（pom 写 4.0.6 需确认） | - |

---

## 【二、400 字项目经历】

### 社区生活圈｜全栈独立开发｜[起止时间请补充]

**项目简介**：面向校园社区的一站式生活服务平台，集成二手交易（生活集市）、社区论坛（社交圈）、纠纷仲裁（正义法庭）三大核心场景，解决线下交易信息分散、纠纷缺乏公开裁决、生活资讯无法集中分享的痛点。

**技术栈**：Vue3 + Pinia + Vue Router + Axios + Vite / Spring Boot + MyBatis + JWT + MySQL / Knife4j + Spring Mail

**核心工作**：

- 基于 Spring Boot + MyBatis 搭建后端四层架构（Controller/Service/Mapper/Entity），采用注解式 SQL，统一 RESTful API 风格与返回格式；设计 5 张核心表（user/product/post/dispute/vote），vote 表使用联合唯一索引保证一人一票
- 实现 JWT 无状态鉴权方案：JJWT 生成含 userId/username/role 的 24h Token，自定义 LoginInterceptor 拦截全局请求，前端 Axios 拦截器 + Vue Router beforeEach 实现前后端双重守卫
- 设计"正义法庭"特色功能：纠纷发布时自动设置 24 小时投票截止期，Service 层采用**查询触发式惰性裁决**（无需定时任务），查询时自动检测过期并统计票数更新为 A胜/B胜/平局；前端实现动态倒计时 + 进度条可视化
- 实现图片上传安全链路：三重校验（后缀白名单 + MIME 类型 + 5MB 限制）+ UUID 重命名防冲突；商品列表使用自定义 Vue3 懒加载指令（IntersectionObserver）+ 骨架屏优化首屏体验
- 邮件建议反馈模块集成 QQ SMTP；点赞操作使用数据库原子 like_count ± 1 + GREATEST 防负数，避免并发竞态；帖子列表 LEFT JOIN 联查作者信息避免 N+1 查询

**成果/亮点**：6 大功能模块、完整的用户-管理员两级权限模型、前后端双重鉴权体系、可视化 API 文档（Knife4j）；正义法庭的惰性自动裁决方案为项目设计亮点，以极简实现达成了定时任务的效果。

（全文约 420 字）

---

## 📋 需要补充的问题清单

以下信息代码中未体现，建议在简历中补上能显著提升说服力的内容：

1. **开发起止时间**：如"2025.03 - 2025.06"（约 3 个月合理）
2. **Spring Boot 版本确认**：pom.xml 写的 4.0.6，目前官方最新稳定版是 3.x 系列，可能是笔误。建议确认后在简历写 Spring Boot 3.x
3. **部署情况**：如果已上线（哪怕是内网演示），写"已部署到 XX 云服务器"能加分；如果没部署，建议补一个 Dockerfile + Nginx 配置
4. **量化数据**：用户数、商品/帖子/案件数量、接口平均响应时间、并发测试结果等——哪怕是本地压测的粗略数据也好
5. **是否有测试代码**：pom.xml 引入了 spring-boot-starter-test，但目录中未见 src/test 下的测试类。建议补几个单元测试，简历写"编写 XX 个单元测试"
