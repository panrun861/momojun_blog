
---

# 个人博客系统功能汇总方案

**架构核心**：Java 17 + Spring Boot 3 + Vue 3 + DDD + Personal AI

## 1. 核心内容域 (Content Context)

*博客的基础，负责内容的生产、存储与展示。*

| 功能模块 | 功能点 | 详细描述 | 技术实现关键点 |
| --- | --- | --- | --- |
| **创作体验** | **沉浸式写作** | 支持 Markdown 实时预览、LaTeX 公式、Mermaid 图表、代码高亮。 | 前端：`MdEditorV3` / `ByteMD`<br>

<br>后端：存储原始内容 |
|  | **版本管理** | (高级) 保存文章的历史修改版本，支持一键回滚。 | 差分存储或快照机制 |
| **检索服务** | **混合搜索** | 关键词搜索 + **语义搜索**（基于意图匹配，如搜“内存溢出”匹配“OOM”）。 | PostgreSQL (`pgvector`) + ElasticSearch (可选) |
| **内容管理** | **生命周期** | 草稿箱、定时发布、置顶、逻辑删除（回收站）、归档。 | DDD 状态模式 (`Draft` -> `Published` -> `Archived`) |
|  | **分类体系** | 多级专栏（Category）+ 标签（Tag）体系。 | 多对多关系设计 |

## 2. AI 智能域 (Intelligence Context)

*利用 LLM 让博客具备“大脑”，实现高度自动化与个性化。*

| 功能模块 | 功能点 | 详细描述 | 技术实现关键点 |
| --- | --- | --- | --- |
| **阅读辅助** | **AI 摘要 (TL;DR)** | 文章发布时自动生成简短摘要和思维导图，置于文章顶部。 | 监听 `ArticlePublished` 事件 -> 调用 LangChain4j |
|  | **RAG 知识库问答** | 侧边栏“数字分身”，访客可针对博客内容提问（如“博主怎么看DDD？”）。 | 向量数据库 + RAG (Retrieval-Augmented Generation) |
| **写作辅助** | **AI Copilot** | 后台编辑器集成 AI 补全、润色、扩写、起标题功能。 | WebSocket / SSE 流式传输 |
|  | **智能 SEO** | 自动分析文章，生成 SEO Title、Meta Description 和推荐 Tags。 | Prompt Engineering |
| **风控** | **内容审查** | 自动检测评论区的垃圾广告或攻击性语言。 | 文本分类模型 |

## 3. 互动与社交域 (Interaction Context)

*建立博主与读者的连接。*

| 功能模块 | 功能点 | 详细描述 | 技术实现关键点 |
| --- | --- | --- | --- |
| **评论系统** | **多级评论** | 支持嵌套回复、Markdown 语法、表情包、代码块。 | 闭包表 (Closure Table) 或 邻接表 |
| **用户反馈** | **互动指标** | 点赞、踩、文章评分、阅读进度记录。 | Redis HyperLogLog (去重统计) |
| **分享传播** | **社交卡片** | 一键生成精美的文章分享图片（含摘要、二维码）。 | 前端 Canvas / Puppeteer 服务端截图 |
| **认证** | **身份体系** | 第三方登录（GitHub / Google / 微信），JWT 鉴权。 | OAuth2 Client / Spring Security |

## 4. 运维与监控域 (Ops & Monitor Context)

*基于 Spring Boot 3 Micrometer 的全方位可观测性。*

| 维度 | 功能点 | 描述 | 工具栈 |
| --- | --- | --- | --- |
| **Metrics** | **系统仪表盘** | 实时监控 CPU、内存、JVM GC、线程池、DB 连接池。 | Prometheus + Grafana |
| **Tracing** | **全链路追踪** | 追踪请求路径：Browser -> Controller -> Service -> DB -> AI。 | Micrometer Tracing + Zipkin/Jaeger |
| **Logs** | **日志审计** | 集中式日志查询，通过 TraceID 关联日志与指标。 | Loki + Grafana |
| **Business** | **业务大盘** | 今日 PV/UV、热门文章 Top10、API 错误率趋势。 | 自定义 Actuator Metrics |

## 5. 前端体验 (User Experience)

*基于 Vue 3 + TypeScript 的现代前端工程。*

* **暗黑模式 (Dark Mode)**：跟随系统自动切换或手动切换。
* **PWA 支持**：支持安装至桌面/手机，离线缓存访问。
* **骨架屏 (Skeleton)**：数据加载时的优雅占位动画。
* **响应式布局**：完美适配 Mobile, Tablet, Desktop。

---

## 系统模块交互图 (Mermaid)

```mermaid
graph TD
    User(访客/博主)
    
    subgraph Frontend [Vue 3 Client]
        Editor[编辑器]
        Reader[阅读器]
        ChatUI[AI 助手]
    end

    subgraph Backend [Spring Boot 3 Modular Monolith]
        Article[文章模块]
        Comment[评论模块]
        UserMod[用户模块]
        
        subgraph AI_Brain [AI 智能体模块]
            Summarizer[摘要生成器]
            VectorSearch[向量检索服务]
            Bot[对话机器人]
        end
    end

    subgraph Infra [基础设施]
        DB[(PostgreSQL + Vector)]
        Monitor[Prometheus/Grafana]
        LLM[大模型 API]
    end

    User --> Reader
    User --> Editor
    User --> ChatUI

    Editor -->|REST/Command| Article
    Reader -->|Query| Article
    ChatUI -->|SSE Stream| Bot

    Article -->|Domain Event: Published| Summarizer
    Article -->|CRUD| DB
    
    Bot -->|Search| VectorSearch
    VectorSearch -->|Query Embedding| DB
    Bot -->|Call| LLM

    Backend -.->|Metrics/Logs| Monitor

```

---

## 推荐开发路线 (Roadmap)

1. **Phase 1: 基础设施与 MVP**
* 搭建 Spring Boot 3 + DDD 骨架。
* 配置 PostgreSQL + Docker Compose。
* 实现文章 CRUD 和 Markdown 渲染。


2. **Phase 2: 监控与初步 AI**
* 接入 Prometheus + Grafana。
* 实现“发布文章自动生成摘要”功能。


3. **Phase 3: 深度 AI 与 交互**
* 引入 `pgvector` 实现向量搜索。
* 开发 RAG 问答机器人。
* 完善评论系统。