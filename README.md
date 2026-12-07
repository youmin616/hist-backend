# xsg-server —— 宁化一中数字化校史馆平台后端

宁化一中数字化校史馆平台后端：系统底座（认证/RBAC/操作日志/文件上传）、项目管理、资料征集、板块内容三级审核、AI 探查采集、门户配置与访问统计、报表与备份运维。

## 技术栈

- Java 17 + Spring Boot 3.3.5
- Spring Security + JWT (jjwt 0.12.6)
- MyBatis-Plus 3.5.7 + PostgreSQL
- Lombok

## 启动方式

```bash
mvn -DskipTests package
java -jar target/xsg-server-1.0.0.jar
```

> 注意：本项目路径含中文（`F:\planb\校史馆\...`），`mvn spring-boot:run` 在本机
> 会因 fork 出的 JVM classpath 中文路径编码问题报
> `ClassNotFoundException: com.nhyz.xsg.XsgApplication`。请使用
> `java -jar` 方式启动（已验证可正常加载并运行），或将项目放到纯英文路径下
> 再使用 `mvn spring-boot:run`。

服务地址：`http://localhost:8080/api`

## 配置说明

配置按环境拆分（`application.yml` 中 `spring.profiles.active: dev`）：

- `application.yml`：公共配置（端口/context-path、multipart、sql 初始化、MyBatis-Plus、JWT）
- `application-dev.yml`：开发环境（datasource、上传目录、日志、备份配置）
- `application-prod.yml`：生产环境占位（数据库密码用 `${DB_PASSWORD:}` 环境变量注入）

默认连接 `jdbc:postgresql://localhost:5432/xsg`，账号 `postgres`，密码见 `application-dev.yml`。
如本地 PostgreSQL 密码不同，修改 `application-dev.yml` 中：

```yaml
spring:
  datasource:
    username: postgres
    password: 123456   # 改成你的密码
```

建库建表：
- PostgreSQL **不会**自动建库，请先执行：`CREATE DATABASE xsg;`
- `spring.sql.init.mode: always` 会执行 `src/main/resources/sql/schema.sql`（PostgreSQL 方言），全部为 `CREATE TABLE IF NOT EXISTS`，幂等安全；
- 首次启动时 `DataInitializer` 自动插入 4 个内置角色（ADMIN/AUDITOR/EDITOR/VIEWER）、管理员账号、7 个板块、默认项目与门户设置。

## 默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | ADMIN 超级管理员 |

## 接口清单（context-path: /api）

### 认证

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /auth/login | 登录，body `{username, password}`，返回 token + 用户信息 + roles |
| GET | /auth/info | 当前用户信息 + roles |
| POST | /auth/logout | 登出（记录日志） |
| PUT | /auth/password | 修改自己密码，body `{oldPassword, newPassword}` |

### 用户管理 /system/user

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /system/user/page?current&size&username&status | 分页（返回 roleIds，不含密码） |
| GET | /system/user/{id} | 详情 |
| POST | /system/user | 新增（初始密码可指定，默认 123456，可分配角色） |
| PUT | /system/user | 修改（含角色） |
| DELETE | /system/user/{id} | 逻辑删除（禁止删自己和 admin） |
| PUT | /system/user/{id}/status?status=0\|1 | 启用/停用 |
| PUT | /system/user/{id}/reset-password | 重置为 123456 |

### 角色管理 /system/role

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /system/role/list | 全部启用角色 |
| GET | /system/role/page | 分页 |
| POST | /system/role | 新增 |
| PUT | /system/role | 修改（内置角色禁止改 code） |
| DELETE | /system/role/{id} | 删除（内置角色禁止删除） |

### 日志 /system/log

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /system/log/page?current&size&username&module | 操作日志分页 |

### 文件

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /file/upload?bizType=xxx | multipart 上传，返回 `{fileId, url}` |
| GET | /system/file/page | 文件分页列表 |

上传文件保存在 `./uploads/yyyyMM/uuid.后缀`，通过 `/api/files/yyyyMM/uuid.后缀` 访问（无需登录）。
上传上限 50MB。

## 认证方式

除登录与 `/files/**`、`/open/**` 外，其余接口需携带请求头：

```
Authorization: Bearer <token>
```

token 有效期 12 小时（`xsg.jwt.expire-hours` 可调）。

## 内置角色

| code | 名称 |
|---|---|
| ADMIN | 超级管理员 |
| AUDITOR | 审核管理员 |
| EDITOR | 板块编辑员 |
| VIEWER | 只读观察员 |

## 目录结构

扁平分层结构（根包 com.nhyz.xsg）：

```
src/main/java/com/nhyz/xsg/
  XsgApplication.java        启动类 (@MapperScan("com.nhyz.xsg.mapper"))
  common/api/                R 统一返回、PageResult 分页
  config/                    Security/MybatisPlus/Web/数据初始化/AI与备份调度
  controller/                全部 Controller 平铺
  entity/po|dto|vo/          全部实体 / 请求DTO / 视图VO
  exception/                 BizException、全局异常处理
  mapper/                    全部 Mapper 接口平铺
  service/business(+impl)/   业务编排服务(审核流/采集/备份/统计等)
  service/entity(+impl)/     单表 CRUD 服务
  annotation/ + aspect/      @OpLog 操作日志注解与切面
  security/                  JwtUtil、LoginUser、JwtAuthFilter、SecurityUtil
src/main/resources/
  application.yml            公共配置(profiles.active=dev)
  application-dev.yml        开发环境(数据源/上传/备份)
  application-prod.yml       生产环境(密码 ${DB_PASSWORD:} 占位)
  mybatis/mapper/            自定义 SQL XML 目录(当前全部为 BaseMapper, 无 XML)
  sql/schema.sql             全量 DDL(CREATE TABLE IF NOT EXISTS, 幂等)
```

## 说明

- `logs/xsg-server.log` 为运行日志；
- 操作日志通过 `@OpLog` 注解 + AOP 自动记录，成功/失败均入库 `sys_operation_log`；
- 定时任务：AI 采集（默认每天 06:30，`xsg.ai.collect-cron` 可调）、数据库日备份（03:20，保留 30 天）与月备份（每月 1 号 03:40）。
