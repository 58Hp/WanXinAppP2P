# wanxinp2p —— 万信金融 P2P 平台

基于 Spring Boot 3 + Spring Cloud 微服务架构的 P2P 金融平台，包含统一账户服务、用户（C 端）服务、统一认证授权（UAA）服务等微服务，配套网关、注册中心与配置中心，并通过 Seata 实现跨服务的分布式事务。

## 核心组件

### 基础框架

- **Java 21（LTS）**：项目的运行时与编译目标。带来虚拟线程、模式匹配、`switch` 表达式、`record` 等现代语言特性，在并发与代码表达力上都有明显提升。

- **Spring Boot 3.2.12**：整个项目的基础框架，负责自动配置、依赖管理与内嵌 Web 容器，并全面切换到 Jakarta EE 命名空间（`jakarta.*`）。

- **Spring Cloud 2023.0.3 / Spring Cloud Alibaba 2023.0.3.4**：微服务生态组件版本集合，统一管理网关、Nacos、OpenFeign、LoadBalancer 等组件的版本，保证各组件之间的兼容性。

### 微服务基础设施

- **Nacos**（注册中心 + 配置中心）：统一的微服务治理平台。一方面负责服务的注册与发现，服务启动即自动注册、彼此通过服务名互相发现；另一方面集中管理各服务的配置，支持动态刷新，避免配置散落在各服务中。

- **Spring Cloud Gateway**（网关）：基于 WebFlux / Netty 的响应式网关，作为系统统一入口，负责路由转发、跨域（CORS）处理与请求过滤，配合 Nacos 实现按服务名的动态路由。同时作为**资源服务器**，在入口处统一校验 JWT，放行登录/短信等匿名接口，其余请求需携带有效令牌。

- **OpenFeign + Spring Cloud LoadBalancer**（服务调用）：用声明式接口描述服务间调用，配合 LoadBalancer 与 Nacos 自动完成服务发现和客户端负载均衡，让远程调用像调用本地方法一样简洁。

### 认证与授权

- **Spring Authorization Server 1.2.7**（授权服务器）：UAA 服务的核心，负责颁发 JWT 令牌、暴露 OAuth2 / OIDC 端点（令牌、JWK、内省、撤销等），并基于 JDBC 持久化客户端与授权信息。

- **短信验证码扩展授权**：由于 OAuth 2.1 移除了密码模式，项目自定义了一个扩展授权类型 `urn:wanxinp2p:oauth:grant-type:sms`，用于「手机号 + 短信验证码」登录。短信验证码的校验由账户服务完成，UAA 按手机号查询账户后签发 JWT。

- **Spring Security OAuth2 Resource Server**（资源服务器）：用于校验 JWT。网关作为统一入口验签；UAA 自身的过滤链也具备资源服务器能力，保护 `/userinfo` 等自身端点。

### 分布式事务

- **Seata 2.0.0**（AT 模式）：跨服务数据一致性的解决方案。以 Nacos 为注册中心，基于「两阶段提交 + undo 日志」实现自动回滚。业务方法标注 `@GlobalTransactional` 即可将多个服务的本地事务串成全局事务（如用户注册时 Consumer 与 Account 的双写），各参与方数据库需维护 `undo_log` 表。

### 数据层与开发效率

- **MyBatis-Plus 3.5.5**（ORM）：在 MyBatis 之上提供无侵入增强，内置通用 CRUD、条件构造器（`LambdaQueryWrapper`）、分页插件，大幅减少手写 SQL，提升数据访问层开发效率。

- **MapStruct 1.5.5.Final**（对象映射）：在编译期生成类型安全、高性能的对象转换代码（DTO ↔ Entity），相比反射式映射性能更好，且映射错误在编译期即可暴露。

- **springdoc-openapi 2.5.0**（接口文档）：自动扫描 Spring MVC 接口生成 OpenAPI 3.0 文档，并提供 swagger-ui 页面，支持在线查看与调试接口，减少接口文档维护成本。

- **Lombok**（样板代码精简）：通过 `@Data`、`@Slf4j` 等注解在编译期自动生成 getter/setter、日志对象等样板代码，让代码更聚焦业务逻辑。

### 数据存储与中间件

- **ShardingSphere-JDBC 5.5.1**（分库分表 + 读写分离）：交易中心对 project / tender / claim 三张表分片，每表 2 库 × 2 表 = 4 分片。库表用不同 bit 去相关化（库 `(值 >> 22) % 2`，表 `(值 >> 23) % 2`，即用雪花 ID 的**时间戳低位**分片，避开分布不均的序列位）；主键雪花算法；MySQL 一主一从读写分离（3307 写 / 3308 读）。

- **Spring Data Elasticsearch 5.2 + ES 8.x**（检索）：content-search-service 检索标的，索引 `wanxinp2p_project`（IK 分词），由 Logstash 9.5.4 从 MySQL 增量同步（字段名小写对齐）。

- **RocketMQ**（消息）：存管系统向 C 端用户服务发送存管通知（topic `TP_GATEWAY_NOTIFY`，如 `PERSONAL_REGISTER`），异步更新开户状态。

- **Log4j2**（日志）：各服务 `log4j2-dev.xml`，控制台 + 异步滚动文件双输出，mapper 包 DEBUG 打印 SQL。

- **Elastic-Job 3.0.4 + ZooKeeper**（分布式调度）：交易中心用 Elastic-Job 做定时任务（分片调度），ZooKeeper 负责协调（分片分配、失效转移）。ZooKeeper 通过 `Zookeeper/docker-compose.yml` 部署（端口 2181）。

## 模块结构

| 模块 | 职责 |
| --- | --- |
| `wanxinp2p-common` | 公共工具类、统一返回体（RestResponse）、异常与错误码 |
| `wanxinp2p-api` | 对外服务接口定义（Feign 契约）与 DTO 模型 |
| `wanxinp2p-gateway-server` | 网关服务：统一入口、路由转发、跨域处理、JWT 验签（资源服务器） |
| `wanxinp2p-account-service` | 统一账户服务：注册、短信验证码、按手机号查账户、登录等 |
| `wanxinp2p-consumer-service` | 用户（C 端）服务：注册（与账户服务组成分布式事务）等 |
| `wanxinp2p-uaa-service` | 统一认证授权服务：基于 Spring Authorization Server 签发 JWT，支持短信验证码扩展授权登录 |
| `wanxinp2p-depository-agent-service` | 存管代理服务：对接银行存管系统，负责开户请求数据生成、回调验签等 |
| `wanxinp2p-transaction-service` | 交易中心：发标 / 投标 / 债权转让（ShardingSphere 分库分表） |
| `wanxindepository` | 存管系统（模拟银行存管，独立部署，发送存管通知消息） |
| `wanxinp2p-content-search-service` | 内容检索服务：Elasticsearch 检索标的 |
| `wanxinp2p-repayment-service` | 还款服务：还款计划生成、到期还款执行（冻结 → 转账） |
| `wanxinp2p-front-consumer` | C 端前端（uni-app，以 H5 为主） |
| `wanxinp2p-front-manager` | 管理后台前端 |

## 环境依赖

| 组件 | 版本 | 启动方式 |
| --- | --- | --- |
| Nacos Server | 2.5.5 | 本地解压，单机模式 |
| Seata Server | 2.0.0 | 本地解压，注册到 Nacos |
| MySQL（主从） | 8 | 3307 写 / 3308 读，读写分离 |
| Redis | 8.6-alpine | Docker |
| Elasticsearch | 8.x | 9200，索引 `wanxinp2p_project` |
| Logstash | 9.5.4 | MySQL → ES 增量同步 |
| RocketMQ | — | 存管通知消息 `TP_GATEWAY_NOTIFY` |
| ZooKeeper | 3.8 | Docker，Elastic-Job 协调，端口 2181 |

## 迁移升级记录

> 本项目的技术栈升级与组件替换由 **deepseek小鲸鱼** 完成，记录如下。

### 版本升级

| 项目 | 升级前 | 升级后 |
| --- | --- | --- |
| JDK | 8 | 21（LTS） |
| Spring Boot | 2.1.3 | 3.2.12 |
| Spring Cloud | Greenwich | 2023.0.3 |
| Spring Cloud Alibaba | —— | 2023.0.3.4 |
| 命名空间 | javax.* | jakarta.* |

### 组件替换

| 原组件 | 替换为 | 说明 |
| --- | --- | --- |
| Eureka | Nacos | 注册中心 |
| Apollo | Nacos | 配置中心 |
| Zuul | Spring Cloud Gateway | 网关 |
| springfox | springdoc-openapi | 接口文档 |
| Ribbon | Spring Cloud LoadBalancer | 负载均衡 |
| Hystrix | 移除 | 熔断降级 |
| Hmily | Seata 2.0.0 | 分布式事务 |
| 短信调用（OkHttp） | OpenFeign | 服务调用 |

### 关键改造

- **UAA 认证授权重构**：老版 `@EnableAuthorizationServer`（spring-security-oauth2 2.x + JWT）替换为 Spring Authorization Server 1.2.7，并自定义短信验证码扩展授权 `urn:wanxinp2p:oauth:grant-type:sms`，签发 RSA 签名 JWT（含 mobile、tenant_id 等自定义 claims）。
- **网关资源服务器**：网关统一校验 JWT，放行登录/短信/注册等匿名接口，其余请求需携带有效令牌。
- **分布式事务**：Seata 2.0.0（AT 模式）+ Nacos 注册，用户注册（Consumer 与 Account 双写）标注 `@GlobalTransactional`，各参与方库维护 `undo_log` 表。
- **新增模块升级**：`wanxinp2p-depository-agent-service`（存管代理服务）同步升级到 Boot 3 + Nacos + springdoc + MyBatis-Plus 3.5.x，并补全缺失的 api 契约与 DTO。
- **前端适配**：登录页由密码模式改为短信扩展授权，token 接口返回统一 `code/msg` 格式。
- **还款服务升级接入**：`wanxinp2p-repayment-service` 从 Boot 2 升级到 Boot 3（Eureka/Hystrix/Apollo → Nacos，springfox → springdoc），补全 `RepaymentApi` / `ProjectWithTendersDTO`，接入父 pom 与网关路由 `/repayment/**`。
- **配置统一 YAML**：所有子模块的 `application.properties` 统一迁移为 `application.yml`。
- **分布式调度接入**：交易中心接入 Elastic-Job 3.0.4 + ZooKeeper（分片定时任务），ZooKeeper 用 docker-compose 部署。

## 注意事项 / 踩坑记录

1. **Feign 参数必须加注解**：GET 方法参数要显式 `@RequestParam("xxx")`，否则 Feign 当 body 处理报 405。
2. **`@TableId` 用 `IdType.ASSIGN_ID`**：`IdType.INPUT` 会让 ShardingSphere 雪花 ID 不生效，主键为空。
3. **refresh_token 反序列化 allowlist**：自定义 `UserDetails` 需加 `@JsonTypeInfo` + `@JsonAutoDetect` + 注册 Mixin（`OAuth2JacksonConfig`）。
4. **Logstash 9.x 字段小写**：ES 映射与实体按小写对齐；`lowercase_columns` 已移除。
5. **CORS 只留网关一层**：网关 Spring Security `.cors()` 处理，其它服务不要再加，避免重复 `Access-Control-Allow-Origin`。
6. **刷新请求不带 Bearer**：token 端点走 client_id/secret 认证，带过期 JWT 会被网关先拒（401 invalid_token）。
7. **ANTLR 版本冲突**：Seata 传递引入 ANTLR 4.8，与 ShardingSphere 5.5 需要的 4.10.1 冲突（`InvalidClassException`）。父 pom 已统一 `antlr4-runtime:4.10.1`，并在 transaction-service 从 Seata 排除旧版。
8. **Seata AT + 分库分表**：① `client.rm.table-meta-check-enable=false`（逻辑表名在物理库不存在）；② `undo_log` 表每个物理库都要建；③ 分片键不能出现在 UPDATE 的 SET 里，用 `@TableField(updateStrategy = FieldStrategy.NEVER)`。
9. **还款服务 mapper-locations**：自定义 SQL 需配 `mybatis-plus.mapper-locations=classpath*:mybatis/*.xml`，否则报 `Invalid bound statement`。
10. **雪花 ID 低位分布不均**：雪花 ID 最低 12 位是「每毫秒重置的自增序列」，分布不均，直接用 `% 2` 分片会数据倾斜。应右移 22 位跳过 sequence+workerId，用**时间戳低位**分片（`(值 >> 22) % 2` / `(值 >> 23) % 2`）——时间戳每毫秒 +1，低位均匀，且与并发无关。
11. **改分片算法后老数据会找不到**：分片表达式一变，老数据还按旧算法落在旧表，按新算法查询会路由到错误的表。改算法后要么清空分片表重来，要么写脚本按新算法迁移老数据。
