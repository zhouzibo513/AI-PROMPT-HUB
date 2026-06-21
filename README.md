# AI PromptHub — AI Prompt 共享与生成平台

<p align="center">
  <strong>基于 Spring Boot + Vue 3 的 AI 提示词共享与管理平台</strong>
</p>

<p align="center">
  南京航空航天大学 · 软件设计模式与体系结构 · 2026 年课程设计
</p>

---

## 📖 项目简介

**AI PromptHub** 是一个 AI Prompt（提示词）共享与生成平台。用户可以浏览、创建、收藏、点评各种 AI Prompt，平台提供 AI 智能增强、内容审核、个性化排序等完整功能。

本项目是《软件设计模式与体系结构》课程设计作业，重点展示 **14 种设计模式**在真实 Web 应用中的复合运用，以及前后端分离的 MVC 架构设计。

> 🎯 项目目标不是实现复杂 AI 能力，而是通过 Prompt 管理场景，展示设计模式在实际业务中的综合应用。

---

## 🧩 核心特性

| 模块 | 功能 |
|------|------|
| 🔐 用户系统 | 注册 / 登录（JWT 无状态认证）、个人信息管理、角色权限（ROLE_USER / ROLE_ADMIN） |
| 📝 Prompt 管理 | 创建 / 编辑 / 删除、生命周期状态流转（草稿→待审核→已发布→已下架） |
| 🔍 多维度排序 | 最新 / 热度 / 评分，策略模式动态切换（数据库层排序） |
| 🏷️ 分类与标签 | 按分类浏览、标签关联、支持多标签筛选 |
| ❤️ 收藏 & 评分 | 用户收藏、1-5 星评分，自动统计平均分 |
| 💬 评论系统 | 对 Prompt 发表评论，支持逻辑删除 |
| 👥 关注系统 | 关注作者，获取其 Prompt 更新通知 |
| 🤖 AI 增强 | 内容优化建议、智能生成辅助、AI 聊天 |
| 🔒 审核流程 | 敏感词检测 → 内容质量检查 → AI 智能审核 → 管理员终审 |
| 📊 数据导出 | Prompt 导出为 CSV / JSON / Markdown 格式 |
| 📋 管理员后台 | 用户管理、分类管理、敏感词管理、系统配置、日志查看、广播通知 |
| 📈 操作审计 | AOP 操作日志 + 命令模式审计追踪（双层审计） |

---

## 🏗️ 技术栈

### 后端 (Backend)

| 技术 | 说明 |
|------|------|
| **Java 25** | 编程语言 |
| **Spring Boot 4.x** | 应用框架 |
| **Spring MVC** | Web 层（REST API） |
| **Spring Security** | 认证与授权（JWT） |
| **Spring Data JPA** | ORM 与数据访问 |
| **MySQL 8** | 关系型数据库 |
| **Redis** | 缓存（AI 调用缓存 + 会话管理） |
| **RabbitMQ** | 异步消息队列（通知） |
| **Lombok** | 代码生成 |
| **SpringDoc OpenAPI** | API 文档（Swagger UI） |
| **Spring AOP** | 切面编程 |

### 前端 (Frontend)

| 技术 | 说明 |
|------|------|
| **Vue 3** | 前端框架（Composition API） |
| **Vite** | 构建工具 |
| **Element Plus** | UI 组件库 |
| **Pinia** | 状态管理 |
| **Vue Router** | 路由管理 |
| **Axios** | HTTP 请求封装 |
| **marked** | Markdown 渲染 |

---

## 🎨 设计模式应用（14 种）

本项目系统性地应用了 **14 种设计模式**，覆盖创建型、结构型、行为型三大类别：

| 类别 | 设计模式 | 应用场景 | 核心文件 |
|------|---------|---------|---------|
| 📐 **结构型** | **适配器模式** | AI 服务商统一调用（DeepSeek / Mimo）+ 数据格式导出（CSV / JSON / MD） | `adapter/` |
| 📐 **结构型** | **装饰器模式** | AI 服务横切关注点动态组合（日志记录 / 令牌桶限流 / 失败重试） | `decorator/` |
| 📐 **结构型** | **代理模式** | AI 调用缓存（Redis → 内存缓存降级） | `proxy/` |
| 📐 **结构型** | **外观模式** | Prompt 子系统统一入口（CRUD + 查询 + 状态管理三合一） | `facade/` |
| 🎯 **行为型** | **状态模式** | Prompt 生命周期状态管理（DRAFT→PENDING→PUBLISHED→OFFLINE） | `state/` |
| 🎯 **行为型** | **策略模式** | Prompt 列表多维度排序（最新 / 热度 / 评分） | `strategy/` |
| 🎯 **行为型** | **模板方法模式** | 状态变更操作骨架（5 种操作：提交/发布/下架/拒绝/回退） | `template/` |
| 🎯 **行为型** | **责任链模式** | Prompt 审核多节点串联（敏感词→内容质量→AI→管理员） | `review/` |
| 🎯 **行为型** | **观察者模式** | 双通道通知（Spring Event 同步关注 + RabbitMQ 异步评论/收藏） | `event/` + `mq/` |
| 🎯 **行为型** | **命令模式** | 管理员操作封装与审计追踪（16 个接口全覆盖） | `command/` |
| 🏗️ **创建型** | **建造者模式** | VO 对象链式构建 + Entity→VO 转换 | `vo/` |
| 🏗️ **创建型** | **简单工厂模式** | 策略选择 / 导出适配器选择 / 装饰链组装 / 责任链组装 | 多个包 |
| 🎯 **行为型** | **管道模式** | Prompt 详情顺序增强（Markdown 渲染→字数统计→关键词提取→内容预览） | `pipeline/` |
| ✂️ **横切** | **AOP 切面** | @LogOperation 注解驱动操作日志自动记录 | `aop/` + `annotation/` |

> 📌 各模式之间交叉协作（如模板方法 + 状态模式 + 责任链形成"提交审核"完整链路），详见 [设计模式说明文档](设计模式说明文档.md)。

---

## 🗂️ 项目结构

```
AI PromptHub/
├── backend/                        ← 后端 Spring Boot
│   └── src/main/java/com/nuaa/ai_prompthub/
│       ├── controller/             ← REST API 控制器层
│       ├── service/
│       │   └── impl/               ← 业务逻辑实现
│       ├── repository/             ← 数据访问层 (JPA Repository)
│       ├── entity/                 ← JPA 实体
│       ├── dto/                    ← 数据传输对象
│       ├── vo/                     ← 视图对象（建造者模式）
│       ├── state/                  ← 状态模式（Prompt 生命周期）
│       ├── strategy/               ← 策略模式（多维度排序）
│       ├── decorator/              ← 装饰器模式（AI 服务增强）
│       ├── adapter/                ← 适配器模式（AI 服务商 + 数据导出）
│       ├── template/               ← 模板方法模式（操作骨架）
│       ├── proxy/                  ← 代理模式（AI 缓存代理）
│       ├── review/                 ← 责任链模式（审核流程）
│       ├── pipeline/               ← 管道模式（详情增强）
│       ├── command/                ← 命令模式（管理员操作 + 审计）
│       ├── facade/                 ← 外观模式（统一入口）
│       ├── event/                  ← 观察者模式（Spring Event）
│       ├── mq/                     ← 观察者模式（RabbitMQ 异步通知）
│       ├── aop/                    ← AOP 切面（操作日志）
│       ├── annotation/             ← 自定义注解（@LogOperation）
│       ├── config/                 ← 配置类（Security、Redis、RabbitMQ）
│       ├── security/               ← JWT 安全认证
│       ├── exception/              ← 全局异常处理
│       └── common/                 ← 公共工具（Result<T> 统一响应）
│
├── frontend/                       ← 前端 Vue 3
│   └── src/
│       ├── views/                  ← 页面组件（主页、Prompt 列表/详情/创建等）
│       │   └── admin/              ← 管理员页面（8 个后台管理页面）
│       ├── components/             ← 公共组件
│       │   ├── auth/               ← 登录/注册组件
│       │   ├── landing/            ← 首页组件（Hero、Features、Workflow）
│       │   ├── layout/             ← 布局组件（AppLayout、AdminLayout）
│       │   └── ai/                 ← AI 聊天浮动组件
│       ├── api/                    ← Axios 请求封装（11 个 API 模块）
│       ├── router/                 ← Vue Router 路由（含路由守卫）
│       ├── stores/                 ← Pinia 状态管理
│       └── utils/                  ← 工具函数
│
├── pom.xml                         ← Maven 构建配置
└── README.md                       ← 本文件
```

---

## ⚙️ 快速开始

### 环境要求

- **JDK 25+**
- **Node.js 20+**
- **MySQL 8**
- **Redis 6+**
- **RabbitMQ**（可选，用于异步通知）

### 1. 克隆项目

```bash
git clone <repo-url>
cd AI\ PromptHub
```

### 2. 启动数据库

使用 `backend/src/main/resources/db/init.sql` 初始化数据库：

```bash
mysql -u root -p < backend/src/main/resources/db/init.sql
```

### 3. 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

后端默认启动在 `http://localhost:8080`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认启动在 `http://localhost:5173`

### 5. 访问

- 前端页面：`http://localhost:5173`
- Swagger API 文档：`http://localhost:8080/swagger-ui.html`
- 默认管理员账号：`admin` / 密码（见 init.sql 中加密密码）

---

## 🔧 配置说明

关键配置集中在 `backend/src/main/resources/application.yml`，支持环境变量覆盖：

| 环境变量 | 说明 | 默认值 |
|---------|------|--------|
| `DB_HOST` | 数据库主机 | `localhost` |
| `DB_PORT` | 数据库端口 | `3307` |
| `REDIS_HOST` | Redis 主机 | `localhost` |
| `REDIS_PORT` | Redis 端口 | `6380` |
| `RABBITMQ_HOST` | RabbitMQ 主机 | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ 端口 | `5673` |
| `AI_PROVIDER` | AI 服务商 | `deepseek` |
| `DEEPSEEK_API_KEY` | DeepSeek API Key | （需替换） |
| `MIMO_API_KEY` | Mimo API Key | （需替换） |
| `JWT_SECRET` | JWT 签名密钥 | （建议替换） |

> ⚠️ 配置文件中的密钥为开发环境演示值，**生产环境必须替换**。

---

## 📡 API 概览

各 Controller 覆盖的 API 模块：

| 路径 | 说明 |
|------|------|
| `/api/auth/**` | 用户认证（登录、注册、刷新 Token） |
| `/api/prompts/**` | Prompt CRUD + 状态管理 + 审核 |
| `/api/categories/**` | 分类管理 |
| `/api/tags/**` | 标签管理 |
| `/api/comments/**` | 评论管理 |
| `/api/ratings/**` | 评分管理 |
| `/api/favorites/**` | 收藏管理 |
| `/api/follows/**` | 关注管理 |
| `/api/notifications/**` | 通知管理 |
| `/api/admin/**` | 管理员后台 |
| `/api/ai/**` | AI 增强服务 |
| `/api/export/**` | 数据导出 |

详细 API 文档以 Swagger UI 为准。

---

## 🧪 测试

项目包含覆盖所有设计模式核心逻辑的单元测试：

```bash
cd backend
./mvnw test
```

测试覆盖：
- `AdapterPatternTest` — 适配器模式（数据导出 + AI 服务商）
- `DecoratorPatternTest` — 装饰器模式（日志/限流/重试）
- `TemplateMethodTest` — 模板方法模式（各操作执行流程）
- `ProxyPatternTest` — 代理模式（缓存行为）
- `PipelinePatternTest` — 管道模式（详情增强）
- `ReviewChainTest` — 责任链模式（审核流程）
- `PromptStatePatternTest` — 状态模式（状态流转合法性）
- `PromptSortStrategyTest` — 策略模式（排序行为）
- 各 Service 层业务测试（Auth、Prompt、Favorite、Follow、Notification）

---

## 📐 架构设计

### 系统架构

```
Vue 3 前端 (Element Plus + Axios)
      ↕ REST API (JSON) via Vite Proxy
Spring Boot 后端 (Controller → Service → Repository)
      ↕ JPA / JDBC
MySQL 8 (数据库)
      ↕      ↕
Redis (缓存)   RabbitMQ (异步消息)
```

### 前后端分离 + MVC

```
Vue Router (路由控制)
  → Vue Views (视图层)
    → Axios (HTTP 请求)
      → Controller (@RestController)
        → Service (业务逻辑)
          → Repository (数据访问)
            → Database (MySQL)
```

### 安全方案

- **JWT 无状态认证**：登录后返回 Token，前端 Axios 拦截器自动在请求头携带 `Authorization: Bearer <token>`
- **Spring Security 过滤器**：`JwtAuthenticationFilter` 校验 Token，设置 `SecurityContext`
- **角色权限**：`@PreAuthorize("hasRole('ADMIN')")` 方法级权限控制
- **CORS 跨域**：允许前端开发服务器跨域访问

---

## 📝 课程设计说明

### 题目要求

> 基于 Spring Boot 构建一个简单的 Web 应用系统（需包含数据管理及界面展示，体现 MVC 特征及多种设计模式复合使用）。

### 文档要求

> 需包含对 Spring 设计模式的认识、实例应用开发介绍（层次、类设计、数据表设计）、AI 辅助编程说明（如使用）及遇到的问题解决方案。

### AI 辅助开发说明

本项目在开发过程中使用了 AI 辅助编程工具生成代码框架、设计模式模板、UML 图和文档，所有 AI 生成代码均经过人工审核和修改后纳入项目。AI 主要用于：

- 数据库表设计与实体类生成
- Controller / Service 骨架代码
- 设计模式实现模板（状态机、责任链、装饰器等）
- Mermaid 架构图生成
- 测试用例框架

---

## 👤 作者

- **姓名**：周子博
- **学号**：162330114
- **学校**：南京航空航天大学（NUAA）
- **课程**：软件设计模式与体系结构 · 2026

---

## 📄 许可

本项目为课程设计作业，仅供学习参考。
