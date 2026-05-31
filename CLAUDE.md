# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此仓库工作时提供指导。

## 最高约束

**全程使用中文进行交互。** 所有回复、说明、代码注释、commit 信息等均使用中文，技术术语（如类名、方法名、注解名等）除外。

## 项目概览

意象点餐 (YShop Drink) — 多租户扫码点餐系统，支持堂食、外卖、自取。基于 ruoyi-vue-pro 脚手架构建。项目包含三个关联仓库（本仓库仅包含 Java 后端）：
- `yshop-drink`（本仓库）— Java Spring Boot 3 后端
- `yshop-drink-vue` — 管理后台前端（Vue 3 + Element Plus）
- `yshop-drink-uniapp-vue3` — 移动端（Uniapp Vue 3，支持微信小程序 + H5）

## 构建与运行

```bash
# 构建（跳过测试 — 项目标准做法）
cd yshop-drink-boot3
mvn clean install package -Dmaven.test.skip=true

# 运行全部测试
mvn test

# 运行单个测试类
mvn test -pl yshop-module-mall/yshop-module-order-biz -Dtest=StoreOrderServiceTest

# 启动服务（构建完成后）
cd yshop-server
mvn spring-boot:run
# 或在 IDE 中直接运行 YshopServerApplication 主类
```

**环境要求：** JDK 17、MySQL 8、Redis 6+、Maven 3.8+

**数据库初始化：** 将 `yshop-drink-boot3/sql/yixiang-drink-open.sql` 导入 MySQL，然后在 `application-local.yaml` 中配置数据库和 Redis 连接信息。

**激活配置：** 默认为 `local` 环境。`application-local.yaml` 中预期数据库名为 `laochenjia_test`。

服务在 local 环境下运行于 **端口 48081**。Swagger UI 路径 `/swagger-ui`，Knife4j 路径 `/doc.html`。

## 架构

### 模块结构

```
yshop-drink-boot3/
├── yshop-server/              # Spring Boot 入口，资源配置，配置文件
├── yshop-dependencies/        # BOM — 集中管理依赖版本
├── yshop-framework/           # 共享基础设施（common + 各类 starter）
│   ├── yshop-common/          # 基础类型：CommonResult、枚举、异常
│   ├── yshop-spring-boot-starter-web/       # Web 层：过滤器、XSS、Jackson、Swagger
│   ├── yshop-spring-boot-starter-security/  # 认证鉴权：Token 过滤器、@PreAuthenticated、RBAC
│   ├── yshop-spring-boot-starter-mybatis/   # MyBatis Plus + 数据权限 + 多租户
│   ├── yshop-spring-boot-starter-redis/     # Redis + Redisson 缓存
│   ├── yshop-spring-boot-starter-mq/        # 消息队列抽象
│   ├── yshop-spring-boot-starter-job/       # Quartz 定时任务
│   ├── yshop-spring-boot-starter-excel/     # Excel 导入导出
│   ├── yshop-spring-boot-starter-websocket/ # WebSocket 支持
│   ├── yshop-spring-boot-starter-monitor/   # Spring Boot Admin 监控
│   ├── yshop-spring-boot-starter-protection/ # 限流、幂等
│   ├── yshop-spring-boot-starter-biz-tenant/     # 多租户
│   ├── yshop-spring-boot-starter-biz-data-permission/ # 数据权限
│   ├── yshop-spring-boot-starter-biz-ip/    # IP 地址工具
│   └── yshop-spring-boot-starter-test/      # 测试基类
├── yshop-module-system/       # 用户、角色、权限、认证、OAuth2、租户
├── yshop-module-infra/        # 文件上传、配置、代码生成、任务调度、WebSocket
├── yshop-module-mall/         # 核心业务：订单、商品、店铺、门店
├── yshop-module-member/       # 会员/客户管理
├── yshop-module-pay/          # 支付集成（微信支付等）
├── yshop-module-marketing/    # 优惠券
├── yshop-module-mp/           # 微信公众号 / 小程序
├── yshop-module-message/      # 短信、邮件、通知
├── yshop-module-score/        # 积分/会员等级
└── yshop-module-express/      # 物流/快递
```

### API / BIZ 分层

每个业务模块拆分为两个 Maven 子模块：
- **`-api`**：接口定义、枚举、DTO/VO、错误码常量 — 可被其他模块安全依赖。
- **`-biz`**：控制器、服务层、DAL（MyBatis Mapper、数据对象、Redis DAO）— 具体实现，依赖其对应的 `-api`。

### `-biz` 模块包结构约定

```
co.yixiang.yshop.module.<domain>/
├── controller/
│   ├── admin/<feature>/   # 管理后台 API（使用 @PreAuthorize 进行 RBAC 鉴权）
│   └── app/<feature>/     # 移动端/用户端 API（使用 @PreAuthenticated）
├── service/               # 服务接口与实现
├── dal/
│   ├── dataobject/        # MyBatis Plus 实体（DO）
│   ├── mysql/             # MyBatis Plus Mapper（继承 BaseMapperX）
│   └── redis/             # Redis DAO，用于缓存操作
├── convert/               # MapStruct 转换器（DO ↔ VO/DTO）
└── job/                   # Quartz 任务处理器
```

### 请求流程

```
过滤器链：ApiRequestFilter → CacheRequestBodyFilter → TokenAuthenticationFilter → XssFilter → DemoFilter
Controller → Service → Mapper/RedisDAO (DAL)
GlobalResponseBodyHandler 将所有响应包装为 CommonResult
GlobalExceptionHandler 捕获异常 → CommonResult.error(...)
```

### 认证模型

- **管理后台接口**（`/admin-api/**`）：使用 `@PreAuthorize("@ss.hasPermission('...')")` — 基于数据库存储的权限进行 RBAC 鉴权。
- **移动端/用户端接口**（`/app-api/**`）：使用 `@PreAuthenticated` 注解 — 仅要求有效登录（Bearer token）。通过 justauth 实现社交登录（微信小程序、微信公众号、钉钉、企业微信）。
- Token 通过 `Authorization: Bearer <token>` 请求头或 `token` 查询参数传递。
- `SecurityFrameworkUtils.getLoginUserId()` 从安全上下文中获取当前用户 ID。
- local 环境下可通过 `yshop.security.mock-enable: true` 开启模拟登录。

### DAL 模式

- **MyBatis Plus 实体**继承 `BaseDO`（提供 id、createTime、updateTime、creator、updater、deleted 字段）。
- **Mapper** 继承 `BaseMapperX`（增强版 MyBatis Plus BaseMapper，提供批量插入等工具方法）。
- **Redis DAO** 遵循 `yshop-spring-boot-starter-redis` 中的模式 — 使用 `RedisKeyConstants` 定义 Redis Key。
- 逻辑删除为标准做法（`logic-delete-value: 1`）。
- **easy-trans** 框架负责 VO 字段自动翻译（如将响应中的用户 ID 翻译为昵称）。

### API 文档

使用 **SpringDoc OpenAPI + Knife4j**。控制器用 `@Tag(name = "...")` 标注，接口用 `@Operation(summary = "...")` 标注。Swagger UI 路径 `/swagger-ui`，Knife4j 路径 `/doc.html`。

### 配置层级

`application.yaml`（公共配置）→ `application-local.yaml`（本地环境覆盖配置）。自定义配置前缀为 `yshop.*`。多租户默认关闭（`yshop.tenant.enable: false`）。

### 响应格式

所有 API 响应使用 `CommonResult<T>`，包含字段 `code`（整型）、`data`（泛型 T）、`msg`（字符串）。成功状态码为 `0`。静态导入 `CommonResult.success(data)` 是标准的返回方式。

### 核心依赖

- **Hutool** — 通用工具库（StrUtil、ObjectUtil 等，使用广泛）
- **MyBatis Plus + mybatis-plus-join** — ORM，支持联表查询
- **justauth** — 社交登录（微信、钉钉等）
- **easy-trans** — VO 字段自动翻译
- **Knife4j** — API 文档
- **Druid** — 连接池，SQL 监控路径 `/druid/*`
- **Quartz** — 定时任务（JDBC 持久化，支持集群）
- **Redisson** — 分布式锁
- **aj-captcha** — 滑块/图片验证码

### Docker

Docker Compose 配置位于 `script/docker/`。先通过 Maven 容器构建 JAR 包，再执行 `docker compose --env-file docker.env up -d`。详见 `script/docker/Docker-HOWTO.md`。
