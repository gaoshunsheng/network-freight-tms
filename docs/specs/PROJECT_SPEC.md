# Network Freight TMS - Project Specification

## 1. 项目概览

本项目是一个基于 Spring Cloud Alibaba 和 Vue 3 的网络货运平台（TMS）。旨在连接货主和司机，实现货源发布、订单调度、运输跟踪和运费支付的全流程管理。

### 1.1 项目目标

*   **连接货主与司机**: 提供高效的信息匹配平台
*   **全流程数字化**: 从货源发布到运费支付的完整闭环
*   **可扩展架构**: 微服务架构，支持业务快速迭代
*   **高可用性**: 支持高并发访问，保障系统稳定

### 1.2 技术栈

**后端：**
*   **语言**: Java 17
*   **框架**: Spring Boot 3.2.4, Spring Cloud 2023.0.1, Spring Cloud Alibaba 2023.0.1.0
*   **ORM**: MyBatis Plus 3.5.5
*   **服务治理**: Nacos 2.3.2 (注册中心 & 配置中心)
*   **数据库**: MySQL 8.0
*   **缓存**: Redis 7.0
*   **文件存储**: MinIO
*   **网关**: Spring Cloud Gateway
*   **构建工具**: Maven 3.9.6
*   **测试框架**: JUnit 5, Mockito, H2 Database
*   **API 文档**: Knife4j 4.5.0

**前端：**
*   **框架**: Vue 3 (Composition API)
*   **构建工具**: Vite
*   **语言**: TypeScript
*   **UI 组件库**: Element Plus
*   **状态管理**: Pinia
*   **路由**: Vue Router
*   **HTTP 客户端**: Axios
*   **E2E 测试**: Playwright

**基础设施：**
*   **容器化**: Docker, Docker Compose
*   **编排**: Kubernetes (KubeSphere v3.4.1)
*   **CI/CD**: GitHub Actions, Jenkins
*   **监控**: Prometheus, Grafana
*   **日志**: Logback, ELK Stack (可选)

## 2. 系统架构

系统采用微服务架构，模块划分如下：

| 模块名称 | 端口 | 描述 | 状态 |
| :--- | :--- | :--- | :--- |
| `tms-gateway` | 9000 | 网关服务，负责路由转发和统一鉴权 | ✅ 已完成 |
| `tms-user` | 9001 | 用户服务，处理注册、登录、用户信息管理 | ✅ 已完成 |
| `tms-order` | 9004 | 订单服务，处理订单全生命周期管理 | ✅ 已完成 |
| `tms-finance` | 9002 | 财务服务，处理钱包、交易流水、支付 | ✅ 已完成 |
| `tms-common` | N/A | 公共模块，包含工具类、通用 DTO 和异常处理 | ✅ 已完成 |
| `tms-web` | 5173 | 前端 Web 应用 | ✅ 已完成 |

### 2.1 架构图

```
┌─────────────────────────────────────────────────────────────┐
│                      客户端层                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   货主端     │  │   司机端     │  │   管理端     │ │
│  │  (Vue 3)    │  │  (Vue 3)    │  │  (Vue 3)    │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                   API 网关层                             │
│              ┌──────────────────┐                        │
│              │  tms-gateway    │                        │
│              │  (9000)         │                        │
│              └──────────────────┘                        │
└─────────────────────────────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        ▼                 ▼                 ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│  tms-user    │  │  tms-order   │  │ tms-finance  │
│   (9001)     │  │   (9004)     │  │   (9002)     │
└──────────────┘  └──────────────┘  └──────────────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                   基础设施层                             │
│  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐     │
│  │ MySQL  │  │ Redis  │  │ Nacos  │  │ MinIO  │     │
│  └────────┘  └────────┘  └────────┘  └────────┘     │
└─────────────────────────────────────────────────────────────┘
```

## 3. 数据库设计

### 3.1 用户表 (`t_user`)
位于 `tms_user` 库。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `username` | VARCHAR(64) | 用户名 | |
| `mobile` | VARCHAR(11) | 手机号（登录账号） | UNIQUE |
| `password` | VARCHAR(128) | 密码（BCrypt 加密） | |
| `user_type` | INT | 用户类型：1-货主，2-车队长，3-司机 | INDEX |
| `status` | INT | 状态：1-正常，0-禁用 | INDEX |
| `avatar` | VARCHAR(255) | 头像 URL | |
| `create_time` | DATETIME | 创建时间 | INDEX |
| `update_time` | DATETIME | 更新时间 | |

### 3.2 订单表 (`t_order`)
位于 `tms_order` 库。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `order_no` | VARCHAR(64) | 订单号（唯一） | UNIQUE |
| `start_address` | VARCHAR(255) | 发货地 | |
| `end_address` | VARCHAR(255) | 收货地 | |
| `goods_name` | VARCHAR(64) | 货物名称 | |
| `goods_weight` | DECIMAL(10,2) | 货物重量（吨） | |
| `freight_price` | DECIMAL(10,2) | 运费金额（元） | |
| `order_type` | INT | 订单类型：1-普通，2-加急 | INDEX |
| `status` | INT | 订单状态：0-待接单，1-已接单，2-运输中，3-已送达，4-已完成，5-已取消 | INDEX |
| `shipper_id` | BIGINT | 货主 ID | INDEX |
| `driver_id` | BIGINT | 司机 ID | INDEX |
| `vehicle_id` | BIGINT | 车辆 ID | |
| `pay_status` | INT | 支付状态：0-未支付，1-已支付 | |
| `create_time` | DATETIME | 创建时间 | INDEX |
| `update_time` | DATETIME | 更新时间 | |

### 3.3 车辆表 (`t_vehicle`)
位于 `tms_user` 库（Phase 2）。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `vehicle_no` | VARCHAR(20) | 车牌号 | UNIQUE |
| `vehicle_type` | VARCHAR(32) | 车辆类型：货车、厢式车等 | |
| `load_capacity` | DECIMAL(10,2) | 载重（吨） | |
| `driver_id` | BIGINT | 所属司机 ID | INDEX |
| `cert_status` | INT | 认证状态：0-待审核，1-已通过，2-已拒绝 | INDEX |
| `cert_images` | TEXT | 认证图片（JSON 数组） | |
| `create_time` | DATETIME | 创建时间 | |
| `update_time` | DATETIME | 更新时间 | |

### 3.4 钱包表 (`t_wallet`)
位于 `tms_finance` 库（Phase 2）。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `user_id` | BIGINT | 用户 ID | UNIQUE |
| `balance` | DECIMAL(10,2) | 账户余额 | |
| `frozen_amount` | DECIMAL(10,2) | 冻结金额 | |
| `total_income` | DECIMAL(10,2) | 累计收入 | |
| `total_expend` | DECIMAL(10,2) | 累计支出 | |
| `create_time` | DATETIME | 创建时间 | |
| `update_time` | DATETIME | 更新时间 | |

### 3.5 交易流水表 (`t_transaction`)
位于 `tms_finance` 库（Phase 2）。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `transaction_no` | VARCHAR(64) | 交易流水号 | UNIQUE |
| `user_id` | BIGINT | 用户 ID | INDEX |
| `order_id` | BIGINT | 关联订单 ID | INDEX |
| `amount` | DECIMAL(10,2) | 交易金额 | |
| `type` | INT | 交易类型：1-充值，2-提现，3-支付，4-收入 | INDEX |
| `status` | INT | 状态：0-处理中，1-成功，2-失败 | INDEX |
| `remark` | VARCHAR(255) | 备注 | |
| `create_time` | DATETIME | 创建时间 | INDEX |

### 3.6 支付记录表 (`t_payment_record`)
位于 `tms_finance` 库。

| 字段名 | 类型 | 描述 | 索引 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 | PK |
| `payment_no` | VARCHAR(64) | 支付单号 | UNIQUE |
| `order_id` | BIGINT | 订单 ID | INDEX |
| `shipper_id` | BIGINT | 货主 ID | INDEX |
| `driver_id` | BIGINT | 司机 ID | INDEX |
| `amount` | DECIMAL(10,2) | 支付金额 | |
| `platform_fee` | DECIMAL(10,2) | 平台抽成 | |
| `driver_income` | DECIMAL(10,2) | 司机收入 | |
| `status` | INT | 状态：0-待支付，1-已支付，2-已退款 | INDEX |
| `pay_time` | DATETIME | 支付时间 | |
| `create_time` | DATETIME | 创建时间 | INDEX |

## 4. 核心业务流程

### 4.1 角色定义

**Phase 1 - 核心角色：**
*   **货主 (Shipper)**: 发布货源，查看订单，支付运费。
*   **司机 (Driver)**: 在接单大厅抢单，确认装货，确认送达。

**Phase 2 - 扩展角色：**
*   **车队长 (Team Leader)**: 管理车队车辆和司机。
*   **管理员 (Admin)**: 审核车辆资质，管理平台数据。

### 4.2 订单状态机

**Phase 1 - 基础状态流转：**
1.  **发布**: 货主发布订单 -> `status = 0` (待接单)
2.  **接单**: 司机抢单 -> `status = 1` (已接单), 关联 `driver_id`
3.  **装货**: 司机确认装货 -> `status = 2` (运输中)
4.  **送达**: 司机确认送达 -> `status = 3` (已送达/待支付)
5.  **支付**: 货主支付运费 -> `status = 4` (已完成), `pay_status = 1`

**Phase 2 - 扩展状态流转：**
6.  **取消**: 订单取消 -> `status = 5` (已取消)
7.  **退款**: 支付后退款 -> `status = 5` (已取消), `pay_status = 2`

### 4.3 业务流程图

**订单全流程：**
```
货主                    订单系统                    司机
 │                       │                        │
 ├─ 发布货源 ────────────>│                        │
 │                       ├─ 创建订单 (状态0)        │
 │                       │                        │
 │                       │<───────────────────────┤
 │                       │                        ├─ 浏览接单大厅
 │                       │                        │
 │                       │<───────────────────────┤
 │                       │                        ├─ 抢单
 │                       ├─ 更新订单 (状态1)       │
 │                       │                        │
 │                       │                        ├─ 确认装货
 │                       ├─ 更新订单 (状态2)       │
 │                       │                        │
 │                       │                        ├─ 确认送达
 │                       ├─ 更新订单 (状态3)       │
 │                       │                        │
 ├─ 查看订单 ────────────>│                        │
 │                       │                        │
 ├─ 支付运费 ────────────>│                        │
 │                       ├─ 扣除余额              │
 │                       ├─ 记录流水              │
 │                       ├─ 平台抽成              │
 │                       ├─ 司机入账              │
 │                       ├─ 更新订单 (状态4)       │
 │                       │                        │
 └───────────────────────>│                        │
```

## 5. API 接口定义

### 5.1 通用响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": { ... }
}
```

### 5.2 错误码定义

| 错误码 | 描述 |
| :--- | :--- |
| 200 | Success |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |
| 1001 | 订单不存在 |
| 1002 | 订单状态不正确 |
| 1003 | 余额不足 |
| 1004 | 用户不存在 |
| 1005 | 手机号已存在 |
| 1006 | 密码错误 |
| 1007 | 车辆不存在 |
| 1008 | 车辆未认证 |

### 5.3 用户服务 (`/user`)

| 接口 | 方法 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| `/user/register` | POST | 用户注册 | 公开 |
| `/user/login` | POST | 用户登录 | 公开 |
| `/user/info` | GET | 获取用户信息 | 需登录 |
| `/user/avatar/upload` | POST | 上传用户头像 | 需登录 |

**请求示例 - 用户注册：**
```json
POST /user/register
{
  "username": "张三",
  "mobile": "13800138000",
  "password": "123456",
  "userType": 1
}
```

**响应示例：**
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": {
    "userId": 1001,
    "username": "张三",
    "mobile": "13800138000"
  }
}
```

### 5.4 订单服务 (`/order`)

| 接口 | 方法 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| `/order/publish` | POST | 发布货源 | 货主 |
| `/order/list` | GET | 获取订单列表 | 需登录 |
| `/order/detail/{id}` | GET | 获取订单详情 | 需登录 |
| `/order/accept` | POST | 司机接单 | 司机 |
| `/order/load` | POST | 司机确认装货 | 司机 |
| `/order/arrive` | POST | 司机确认送达 | 司机 |
| `/order/pay` | POST | 货主支付运费 | 货主 |

**请求示例 - 发布货源：**
```json
POST /order/publish
{
  "startAddress": "北京市朝阳区",
  "endAddress": "上海市浦东新区",
  "goodsName": "电子产品",
  "goodsWeight": 5.5,
  "freightPrice": 2000.00,
  "orderType": 1
}
```

**请求示例 - 司机接单：**
```json
POST /order/accept
{
  "orderId": 1001,
  "driverId": 2001,
  "vehicleId": 3001
}
```

### 5.5 财务服务 (`/finance`)

| 接口 | 方法 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| `/wallet/info` | GET | 获取钱包信息 | 需登录 |
| `/wallet/recharge` | POST | 钱包充值 | 需登录 |
| `/wallet/withdraw` | POST | 申请提现 | 需登录 |
| `/wallet/transactions` | GET | 交易流水列表 | 需登录 |
| `/payment/pay` | POST | 支付运费 | 货主 |

**请求示例 - 钱包充值：**
```json
POST /wallet/recharge
{
  "amount": 1000.00,
  "payMethod": "alipay"
}
```

**请求示例 - 支付运费：**
```json
POST /payment/pay
{
  "orderId": 1001,
  "shipperId": 1001
}
```

### 5.6 文件服务 (`/file`)

| 接口 | 方法 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| `/file/upload` | POST | 文件上传 | 需登录 |
| `/file/download/{id}` | GET | 文件下载 | 需登录 |

## 6. 环境配置

### 6.1 开发环境

*   **Nacos 地址**: `127.0.0.1:8848` (Namespace: public)
*   **MySQL 地址**: `127.0.0.1:3306` (Root/Root)
*   **Redis 地址**: `127.0.0.1:6379`
*   **MinIO 地址**: `127.0.0.1:9000` (minioadmin/minioadmin)
*   **前端开发服务器**: `http://localhost:5173`

### 6.2 测试环境

*   **Kubernetes 集群**: KubeSphere v3.4.1
*   **服务发现**: Nacos 集群
*   **数据库**: MySQL 主从集群
*   **缓存**: Redis 集群

### 6.3 生产环境

*   **容器编排**: Kubernetes
*   **负载均衡**: Nginx / Traefik
*   **监控告警**: Prometheus + Grafana
*   **日志收集**: ELK Stack

## 7. 编译与部署指南

### 7.1 前置要求

*   **JDK**: 17+
*   **Maven**: 3.9+ (建议使用项目内置或本地已安装版本)
*   **Node.js**: 16+ (推荐 18.x)
*   **Docker**: 支持 Docker Compose
*   **kubectl**: Kubernetes 命令行工具（可选）

### 7.2 基础设施启动

确保 Docker 正在运行，然后在项目根目录下执行：
```bash
docker-compose up -d
```

检查服务状态（MySQL, Nacos, Redis, MinIO）：
```bash
docker-compose ps
```

### 7.3 后端服务部署

#### 7.3.1 编译打包
在项目根目录执行 Maven 打包命令（跳过测试）：
```bash
# 使用系统 Maven
mvn clean package -DskipTests

# 或使用指定路径的 Maven (示例)
/path/to/maven/bin/mvn clean package -DskipTests
```

#### 7.3.2 启动服务
按顺序启动以下微服务（建议在不同终端窗口运行）：
```bash
# 1. 启动网关服务 (Port: 9000)
java -jar tms-gateway/target/tms-gateway-1.0.0-SNAPSHOT.jar

# 2. 启动用户服务 (Port: 9001)
java -jar tms-user/target/tms-user-1.0.0-SNAPSHOT.jar

# 3. 启动财务服务 (Port: 9002)
java -jar tms-finance/target/tms-finance-1.0.0-SNAPSHOT.jar

# 4. 启动订单服务 (Port: 9004)
java -jar tms-order/target/tms-order-1.0.0-SNAPSHOT.jar
```

### 7.4 前端应用部署

进入 `tms-web` 目录：
1.  **安装依赖**
    ```bash
    cd tms-web
    npm install
    ```

2.  **启动开发服务器**
    ```bash
    npm run dev
    ```
    访问地址：[http://localhost:5173](http://localhost:5173)

3.  **生产构建**
    ```bash
    npm run build
    ```
    构建产物位于 `dist/` 目录。

### 7.5 Docker 部署

#### 7.5.1 构建镜像
```bash
# 构建所有服务镜像
./build-images.sh

# 或单独构建
docker build -t tms-gateway:latest -f docker/backend/Dockerfile tms-gateway/
```

#### 7.5.2 Kubernetes 部署
```bash
# 部署到 KubeSphere
kubectl apply -f k8s/infrastructure/
kubectl apply -f k8s/microservices/
```

## 8. 测试

### 8.1 单元测试

运行所有单元测试：
```bash
mvn test
```

运行指定模块测试：
```bash
mvn test -pl tms-order
```

生成覆盖率报告：
```bash
mvn clean test jacoco:report
```

### 8.2 集成测试

运行订单全流程集成测试：
```bash
mvn test -Dtest=OrderLifecycleIntegrationTest
```

### 8.3 E2E 测试 (Playwright)

安装 Playwright：
```bash
cd tms-web
npm install -D @playwright/test
npx playwright install
```

运行 E2E 测试：
```bash
npm run test:e2e
```

## 9. 运维与支持

### 9.1 API 管理

*   集成 **Knife4j** (增强版 Swagger)，实现美观的接口文档自动生成与在线调试。
*   规范：所有 Controller 与 DTO 需添加 Swagger 注解（`@Tag`, `@Operation`, `@Schema`）。
*   访问地址：`http://localhost:9000/doc.html`

### 9.2 容器化与编排

*   **Docker**: 所有微服务提供 `Dockerfile`，支持一键构建镜像。
*   **Kubernetes (K8s)**:
    *   提供 Helm Chart 或 K8s YAML 配置文件。
    *   支持 ConfigMap 管理配置，Secret 管理敏感信息。
    *   利用 K8s Service 实现服务发现与负载均衡。

### 9.3 日志管理

*   **统一日志**: 使用 AOP + Logback 实现统一日志收集。
*   **日志格式**: JSON 格式，便于 ELK 解析。
*   **日志级别**: 开发环境 DEBUG，生产环境 INFO。

### 9.4 监控告警

*   **应用监控**: Spring Boot Actuator + Prometheus
*   **可视化**: Grafana Dashboard
*   **告警规则**: 响应时间 > 1s、错误率 > 1%、服务不可用

## 10. 安全与鉴权

### 10.1 认证机制

*   **JWT Token**: 基于 JSON Web Token 的无状态认证
*   **Token 生成**: 登录成功后生成 Token
*   **Token 验证**: 网关层统一验证 Token 有效性
*   **Token 刷新**: 支持 Token 刷新机制

### 10.2 鉴权机制

*   **角色权限**: 基于角色的访问控制（RBAC）
*   **接口鉴权**: 网关层统一鉴权
*   **数据权限**: 用户只能访问自己的数据

### 10.3 数据安全

*   **密码加密**: 使用 BCrypt 加密存储
*   **敏感信息**: 手机号、身份证号脱敏显示
*   **传输加密**: HTTPS 加密传输

## 11. 性能优化

### 11.1 缓存策略

*   **Redis 缓存**: 热点数据缓存
*   **本地缓存**: Caffeine 本地缓存
*   **缓存更新**: 读写穿透、缓存雪崩防护

### 11.2 数据库优化

*   **索引优化**: 合理设计索引
*   **分库分表**: 订单表按时间分表
*   **读写分离**: 主从复制，读写分离

### 11.3 并发控制

*   **分布式锁**: Redis 分布式锁防止超卖
*   **限流**: 网关层限流保护
*   **熔断降级**: Sentinel 熔断降级

## 12. 相关文档

*   [TASKS.md](../../TASKS.md) - 开发任务清单
*   [TEST_PLAN.md](../qa/TEST_PLAN.md) - 测试方案
*   [REQUIREMENTS.md](./REQUIREMENTS.md) - 需求文档
*   [K8S_DEPLOY.md](../ops/K8S_DEPLOY.md) - Kubernetes 部署指南

## 13. 附录

### 13.1 常用命令

**后端：**
```bash
# 编译打包
mvn clean package -DskipTests

# 运行测试
mvn test

# 启动服务
java -jar target/tms-xxx-1.0.0-SNAPSHOT.jar

# 查看 Nacos 配置
curl http://127.0.0.1:8848/nacos/v1/cs/configs?dataId=xxx&group=DEFAULT_GROUP
```

**前端：**
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 生产构建
npm run build

# 运行 E2E 测试
npm run test:e2e
```

**Docker：**
```bash
# 启动基础设施
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 构建镜像
docker build -t tms-gateway:latest .

# 推送镜像
docker push registry.example.com/tms-gateway:latest
```

**Kubernetes：**
```bash
# 部署应用
kubectl apply -f k8s/microservices/

# 查看 Pod 状态
kubectl get pods -n tms

# 查看日志
kubectl logs -f deployment/tms-order -n tms

# 扩容
kubectl scale deployment tms-order --replicas=3 -n tms
```

### 13.2 故障排查

**服务启动失败：**
1. 检查端口是否被占用：`lsof -i :9000`
2. 检查 Nacos 连接：`curl http://127.0.0.1:8848/nacos`
3. 查看日志文件：`tail -f logs/tms-order.log`

**数据库连接失败：**
1. 检查 MySQL 是否启动：`docker ps | grep mysql`
2. 检查连接配置：`application.yml`
3. 测试连接：`mysql -h127.0.0.1 -uroot -pRoot`

**前端构建失败：**
1. 清除缓存：`rm -rf node_modules package-lock.json`
2. 重新安装：`npm install`
3. 检查 Node 版本：`node -v`

### 13.3 联系方式

*   **项目负责人**: [待填写]
*   **技术支持**: [待填写]
*   **问题反馈**: GitHub Issues
