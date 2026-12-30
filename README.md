[README.md](https://github.com/user-attachments/files/37011013/README.md)
# campus-packages-proxy（校园快递代取服务平台）

基于 Spring Boot + Vue 3 前后端分离的校园快递代取系统。发单同学发布代取需求（取件码、取件点、送达楼栋与地址、赏金），接单同学抢单后依次推进「已取件 → 已送达」，发单人确认完成后赏金从发单人余额划到接单人余额；全程有状态流转、钱包流水与申诉仲裁。

> 课程设计项目：Web 应用开发课程设计（08160234）

---

## 1. 技术栈与环境版本

### 1.1 技术栈

| 层次    | 技术                                    |
| ----- | ------------------------------------- |
| 后端框架  | Spring Boot 4.2.1（parent），Java 17     |
| 持久层   | Spring Data JPA + Hibernate，MySQL 8.0 |
| 数据库驱动 | mysql-connector-j（runtime）            |
| 辅助    | Lombok                                |
| 前端框架  | Vue 3.5.48 + Vue Router 4.6.5         |
| UI 组件 | Element Plus 2.14.10                  |
| 请求库   | Axios 1.23.0（baseURL `/api`）          |
| 构建工具  | Maven（含 `mvnw` 包装器）、Vite 8.4.5        |
| 运行模式  | 前后端分离，Vite 开发服务器把 `/api` 代理到后端 8080   |

### 1.2 必需环境（本机已验证）

| 环境      | 要求版本              | 本机实测            | 说明                             |
| ------- | ----------------- | --------------- | ------------------------------ |
| JDK     | 17 及以上            | OpenJDK 17.0.13 | Spring Boot 4.2.1 最低要求 Java 17 |
| Maven   | 3.6.3 及以上         | 用自带 `mvnw` 即可   | 无需单独安装 Maven                   |
| MySQL   | 8.0               | MySQL 8.0       | 5.7 也可，但需注意 `utf8mb4` 与驱动版本    |
| Node.js | 20.19+ 或 22.12+   | v22.23.2        | Vite 8 的最低要求                   |
| npm     | 10 及以上            | 10.9.8          | 随 Node 安装                      |
| 浏览器     | Chrome / Edge 最新版 | —               | 建议用 Chrome                     |

查看版本：

```bash
java -version
node -v
npm -v
mysql --version
```

---

## 2. 目录结构

```
compus-packages-proxy/
├── pom.xml                          # Maven 配置（artifactId=cpp）
├── mvnw / mvnw.cmd                  # Maven 包装器
├── src/main/java/com/example/cpp/
│   ├── CompusPackagesProxyApplication.java   # 启动类
│   ├── common/                      # 公共契约
│   │   ├── Result.java              # 统一返回结构 code/message/data
│   │   ├── OrderStatus.java         # 订单状态常量（6 个中文状态）
│   │   └── GlobalExceptionHandler.java       # 全局异常处理
│   ├── controller/                  # 6 个控制器（Auth / Publish / Grab / Flow / Appeal / Wallet）
│   ├── service/                     # 5 个业务服务
│   ├── entity/                      # 4 个实体（SysUser / ExpressOrder / OrderAppeal / WalletLog）
│   └── repository/                  # 4 个 JPA 仓库
├── src/main/resources/
│   ├── application.yaml             # 数据源与端口配置
│   └── db/init.sql                  # 建库建表 + 种子账号（唯一 SQL 脚本）
└── frontend/
    ├── package.json
    ├── vite.config.js               # 端口 5173，/api 代理到 8080
    └── src/
        ├── main.js                  # 挂载 $fmtMoney、$ORDER_STATUS、Element Plus 图标
        ├── api/request.js           # Axios 实例 + 双拦截器
        ├── router/index.js          # 路由表 + 登录守卫
        ├── layouts/MainLayout.vue   # 业务页统一布局
        ├── components/PaginationBar.vue
        └── views/                   # Login / Register / Publish / Grab / Flow / Query / AdminAppeal / Stats / Wallet
```

---

## 3. 数据库准备

数据库名：**`campus_express`**（字符集 `utf8mb4`），四张表：`sys_user`、`express_order`、`order_appeal`、`wallet_log`。

### 方式一：Navicat / DataGrip 图形化导入（推荐）

1. 连接本机 MySQL（默认 `localhost:3306`，用户 `root`）；
2. 打开 `src/main/resources/db/init.sql`；
3. 在查询窗口执行整个脚本（脚本已含 `CREATE DATABASE` 与 `USE`，无需先建库）；
4. 刷新左侧库列表，确认出现 `campus_express`，并含 4 张表和 4 条用户数据。

### 方式二：命令行导入

```bash
# 在项目根目录执行，密码处替换为你自己的 root 密码
mysql -u root -p < src/main/resources/db/init.sql
```

### 方式三：MySQL Workbench

`File → Open SQL Script` 选中 `init.sql` → 点闪电图标执行。

### 校验是否导入成功

```sql
USE campus_express;
SHOW TABLES;                 -- 应输出 4 张表
SELECT id, username, role, balance FROM sys_user;   -- 应有 4 条记录
```

> `init.sql` 可重复执行：建库建表均带 `IF NOT EXISTS`，种子账号使用 `ON DUPLICATE KEY UPDATE`，重复导入不会产生重复用户，也不会重置已有余额。

---

## 4. 配置修改（按需）

配置文件：`src/main/resources/application.yaml`

```yaml
spring:
  datasource:
    url: "jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:campus_express}?..."
    username: "${DB_USER:root}"
    password: "${DB_PASSWORD:1433223}"
```

- **默认账号密码：`root` / `1433223`**。若本机 MySQL 密码不同，直接改 `password` 一行，或设置环境变量 `DB_PASSWORD`；
- 数据库不在本机时，改 `DB_HOST` / `DB_PORT` / `DB_NAME`（也可用环境变量覆盖，无需改代码）；
- 后端端口未显式配置，按 Spring Boot 默认 **8080** 启动；如需改端口，在 `application.yaml` 增加：

```yaml
server:
  port: 8080
```

---

## 5. 启动命令

### 5.1 启动后端（端口 8080）

**方式一：IDEA 运行（推荐）**
用 IntelliJ IDEA 打开项目根目录 → 等待 Maven 依赖下载完成 → 运行 `CompusPackagesProxyApplication` 的 `main` 方法。
控制台出现 `Tomcat started on port 8080` 即启动成功。

**方式二：命令行（Windows）**

```powershell
# 在项目根目录
.\mvnw.cmd spring-boot:run
```

**方式三：命令行（macOS / Linux / Git Bash）**

```bash
./mvnw spring-boot:run
```

**方式四：打包后运行**

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\cpp-0.0.1-SNAPSHOT.jar
```

验证后端是否起来（另开一个终端）：

```bash
curl http://localhost:8080/api/orders/pending
```

返回形如 `{"code":200,"message":"ok","data":[...]}` 即为正常。

### 5.2 启动前端（端口 5173）

```bash
cd frontend
npm install          # 首次运行，或依赖有变更时执行
npm run dev
```

控制台输出 `Local: http://localhost:5173/` 后，用浏览器打开该地址。
`vite.config.js` 已配置代理：前端所有 `/api/**` 请求转发到 `http://localhost:8080`，因此**必须先启动后端**。

> 注意：两个终端分别启动，后端与前端都要运行；只开前端会出现「网络异常」。

### 5.3 前端生产构建

```bash
cd frontend
npm run build        # 产物在 frontend/dist/
npm run preview      # 本地预览构建结果
```

生产部署时把 `dist/` 交给 Nginx 等静态服务器，并把 `/api` 反向代理到后端 8080；由于路由使用 history 模式，Nginx 需配置 `try_files $uri $uri/ /index.html;`，否则刷新业务页会 404。

---

## 6. 默认账号与密码

所有种子账号密码统一为 **`123456`**：

| 用户名     | 密码       | 昵称  | 角色    | 初始余额   | 用途            |
| ------- | -------- | --- | ----- | ------ | ------------- |
| `admin` | `123456` | 管理员 | ADMIN | 0.00   | 审核申诉、查看全部用户   |
| `li`    | `123456` | 李涛  | USER  | 100.00 | 发单 / 接单（组长账号） |
| `zhang` | `123456` | 张同学 | USER  | 100.00 | 发单 / 接单       |
| `wang`  | `123456` | 王同学 | USER  | 100.00 | 发单 / 接单       |

登录页底部已列出测试账号提示。注册的新用户默认角色 `USER`、余额 `0.00`，需先充值才能发单（赏金最低 3 元）。

---

## 7. 功能与非功能约定

### 7.1 页面与访问路径

| 路径              | 页面    | 说明                             |
| --------------- | ----- | ------------------------------ |
| `/login`        | 登录    | 独立页，不套布局                       |
| `/register`     | 注册    | 用户名、密码、手机号（`^1\d{10}$`）校验 + 查重 |
| `/publish`      | 我的发布  | 发布 / 修改 / 取消订单，8 秒轮询刷新         |
| `/grab`         | 待接单大厅 | 按楼栋筛选、抢单                       |
| `/flow`         | 我的接单  | 已取件 / 已送达 / 确认完成               |
| `/query`        | 订单查询  | 关键字检索、个人统计                     |
| `/admin/appeal` | 申诉审核  | 仅 ADMIN 可进，通过 / 驳回             |
| `/stats`        | 统计    | 个人订单与金额统计                      |
| `/wallet`       | 我的钱包  | 余额、流水、充值                       |

未登录访问任何业务页会被路由守卫重定向到 `/login`。

### 7.2 关键业务规则（便于验收对照）

- 订单状态共 6 个中文常量：`待接单 / 已接单 / 已取件 / 已送达 / 已完成 / 已取消`；
- 赏金最低 3 元、最多两位小数；发布时按「余额 − 未完成订单赏金合计」做虚拟冻结校验；
- 同一接单人最多同时持 5 个进行中订单，且不能接自己发布的单；
- 抢单使用条件 UPDATE，先到先得，被抢后返回「手慢了，订单已被他人接走」；
- 只能修改 / 取消自己发布的、且仍为「待接单」的订单；
- 完成结算在事务内完成：发单人扣款 + 接单人入账，钱包流水按 `(user_id, order_id, direction)` 唯一约束保证幂等；
- 充值单笔上限 200 元，余额上限 999.99 元；
- 存在「待审核」申诉的订单不可推进流转；
- 统一返回结构 `Result<T>`：`code`（200 成功 / 500 失败）、`message`、`data`；异常由 `GlobalExceptionHandler` 统一转成该结构；
- 身份识别通过请求头 `X-User-Id`、`X-User-Role` 传递（课堂简化方案，非正式鉴权）。

---

## 8. 主要接口一览

统一前缀 `/api`，返回结构统一为 `Result`。

| 模块  | 方法与路径                       | 说明              |
| --- | --------------------------- | --------------- |
| 认证  | `POST /auth/login`          | 登录，返回用户信息       |
|     | `POST /auth/register`       | 注册              |
|     | `GET /auth/users`           | 用户列表（仅 ADMIN）   |
|     | `PUT /auth/profile`         | 修改资料（手机号查重）     |
|     | `PUT /auth/password`        | 修改密码            |
| 发布  | `POST /orders`              | 发布订单            |
|     | `PUT /orders/{id}`          | 修改订单（仅待接单、仅本人）  |
|     | `PUT /orders/{id}/cancel`   | 取消订单            |
|     | `GET /orders/my-published`  | 我的发布（分页）        |
| 接单  | `GET /orders/pending`       | 待接单列表           |
|     | `PUT /orders/{id}/grab`     | 抢单              |
| 流转  | `GET /orders/my-grabbed`    | 我的接单            |
|     | `PUT /orders/{id}/pickup`   | 已取件             |
|     | `PUT /orders/{id}/deliver`  | 已送达             |
|     | `PUT /orders/{id}/finish`   | 确认完成并结算（仅发单人）   |
| 申诉  | `POST /appeals`             | 提交申诉            |
|     | `GET /appeals`              | 申诉列表（按角色分范围）    |
|     | `PUT /appeals/{id}/approve` | 审核通过（已送达则撤销并结算） |
|     | `PUT /appeals/{id}/reject`  | 驳回              |
|     | `PUT /appeals/{id}/cancel`  | 自行撤回            |
|     | `GET /orders/search`        | 订单检索            |
|     | `GET /stats/user/{userId}`  | 个人统计            |
| 钱包  | `GET /wallet/balance`       | 查询余额            |
|     | `GET /wallet/logs`          | 钱包流水            |
|     | `POST /wallet/recharge`     | 充值              |

---

## 9. 常见问题排查

| 现象                                      | 原因与处理                                                                   |
| --------------------------------------- | ----------------------------------------------------------------------- |
| 启动报 `Access denied for user 'root'`     | `application.yaml` 里密码与本机 MySQL 不一致，改成自己的密码                             |
| 启动报 `Unknown database 'campus_express'` | 未导入 `init.sql`，按第 3 节导入                                                 |
| 启动报 `Port 8080 was already in use`      | 端口被占用，改 `server.port` 或结束占用进程：`netstat -ano \| findstr :8080` 后按 PID 结束 |
| 前端打开后接口全部「网络异常」                         | 后端没启动，或后端不在 8080；确认 `vite.config.js` 代理目标                               |
| `npm install` 报 Node 版本错误               | Node 低于 20.19，Vite 8 无法运行，升级 Node                                       |
| 页面中文乱码                                  | 库/表未使用 `utf8mb4`，重新按脚本建库；连接串已带 `characterEncoding=UTF-8`                |
| 刷新业务页 404                               | 开发环境由 Vite 处理不会有此问题，生产 Nginx 需配 `try_files`                             |
| 抢单后列表不刷新                                | 发布/接单页每 8 秒轮询一次，稍等或手动刷新                                                 |
| 登录后立刻被踢回登录页                             | 浏览器 localStorage 被清空，重新登录；或用了无痕窗口                                       |

---

## 10. 已知限制（课程设计范围外）

- 密码为明文存储，未做加密与加盐；
- 身份仅依赖请求头 `X-User-Id` / `X-User-Role`，可被伪造，未引入 Token / Session 鉴权；
- 未对接真实支付，余额为平台内虚拟余额；
- 未做消息推送，列表状态依靠前端轮询。

---

## 11. 团队分工

| 成员     | 负责模块                                                                                                                                                 |
| ------ | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| 李涛（组长） | 项目架构与公共契约（`Result`、`OrderStatus`、全局异常）、实体与 Repository 层、认证注册（`AuthController`）、订单发布与余额冻结（`OrderPublishService`）、数据库脚本 `init.sql`、前端登录页与发布页、整体集成与代码评审 |
| 韩佳兵    | 待接单大厅与抢单（`OrderGrabService`、`Grab.vue`）                                                                                                              |
| 刘世通    | 订单流转：取件、送达、完成结算（`OrderFlowService`、`Flow.vue`）                                                                                                       |
| 冯栋浩    | 申诉提交与审核、订单查询与个人统计（`AppealService`、`AdminAppeal.vue`、`Query.vue`、`Stats.vue`）                                                                         |
| 姚俊雨    | 钱包充值与流水、前端整体框架（`WalletService`、`MainLayout.vue`、路由与请求封装、`Wallet.vue`）                                                                                |
