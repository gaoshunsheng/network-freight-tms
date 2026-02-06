# Network Freight TMS - Project Specification

## 1. 项目概览

本项目是一个基于 Spring Cloud Alibaba 和 Vue 3 的网络货运平台（TMS）。旨在连接货主和司机，实现货源发布、订单调度、运输跟踪和运费支付的全流程管理。

### 1.1 技术栈

**后端：**
*   **语言**: Java 17
*   **框架**: Spring Boot 3.2.4, Spring Cloud 2023.0.1, Spring Cloud Alibaba 2023.0.1.0
*   **ORM**: MyBatis Plus 3.5.5
*   **服务治理**: Nacos 2.3.2 (注册中心 & 配置中心)
*   **数据库**: MySQL 8.0
*   **构建工具**: Maven 3.9.6

**前端：**
*   **框架**: Vue 3 (Composition API)
*   **构建工具**: Vite
*   **语言**: TypeScript
*   **UI 组件库**: Element Plus
*   **状态管理**: Pinia
*   **路由**: Vue Router

**基础设施：**
*   Docker Compose (MySQL, Nacos, Redis, MinIO)

## 2. 系统架构

系统采用微服务架构，模块划分如下：

| 模块名称 | 端口 | 描述 |
| :--- | :--- | :--- |
| `tms-gateway` | 9000 | 网关服务，负责路由转发和统一鉴权（规划中） |
| `tms-user` | 9001 | 用户服务，处理注册、登录、用户信息管理 |
| `tms-order` | 9004 | 订单服务，处理订单全生命周期管理 |
| `tms-finance` | TBD | 财务服务（规划中） |
| `tms-common` | N/A | 公共模块，包含工具类、通用 DTO 和异常处理 |
| `tms-web` | 5173 | 前端 Web 应用 |

## 3. 数据库设计

### 3.1 用户表 (`t_user`)
位于 `tms_user` 库。

| 字段名 | 类型 | 描述 |
| :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 |
| `username` | VARCHAR | 用户名 |
| `mobile` | VARCHAR | 手机号（登录账号） |
| `password` | VARCHAR | 密码（加密存储） |
| `user_type` | INT | 用户类型：1-货主，2-车队长，3-司机 |
| `status` | INT | 状态：1-正常，0-禁用 |
| `avatar` | VARCHAR | 头像 URL |
| `create_time` | DATETIME | 创建时间 |
| `update_time` | DATETIME | 更新时间 |

### 3.2 订单表 (`t_order`)
位于 `tms_order` 库。

| 字段名 | 类型 | 描述 |
| :--- | :--- | :--- |
| `id` | BIGINT | 主键，自增 |
| `order_no` | VARCHAR | 订单号（唯一） |
| `start_address` | VARCHAR | 发货地 |
| `end_address` | VARCHAR | 收货地 |
| `goods_name` | VARCHAR | 货物名称 |
| `goods_weight` | DECIMAL | 货物重量（吨） |
| `freight_price` | DECIMAL | 运费金额（元） |
| `order_type` | INT | 订单类型：1-普通，2-加急 |
| `status` | INT | 订单状态：0-待接单，1-已接单，2-运输中，3-已送达/待支付，4-已完成，5-已取消 |
| `shipper_id` | BIGINT | 货主 ID |
| `driver_id` | BIGINT | 司机 ID |
| `vehicle_id` | BIGINT | 车辆 ID |
| `pay_status` | INT | 支付状态：0-未支付，1-已支付 |
| `create_time` | DATETIME | 创建时间 |
| `update_time` | DATETIME | 更新时间 |

## 4. 核心业务流程 (Phase 1)

### 4.1 角色定义
*   **货主 (Shipper)**: 发布货源，查看订单，支付运费。
*   **司机 (Driver)**: 在接单大厅抢单，确认装货，确认送达。

### 4.2 订单状态机
1.  **发布**: 货主发布订单 -> `status = 0` (待接单)
2.  **接单**: 司机抢单 -> `status = 1` (已接单), 关联 `driver_id`
3.  **装货**: 司机确认装货 -> `status = 2` (运输中)
4.  **送达**: 司机确认送达 -> `status = 3` (已送达/待支付)
5.  **支付**: 货主支付运费 -> `status = 4` (已完成), `pay_status = 1`

## 5. API 接口定义

### 5.1 用户服务 (`/user`)
*   `POST /user/register`: 用户注册
*   `POST /user/login`: 用户登录

### 5.2 订单服务 (`/order`)
*   `POST /order/publish`: 发布货源 (仅货主)
*   `GET /order/list`: 获取订单列表 (分页，根据用户类型过滤)
*   `POST /order/accept`: 司机接单
*   `POST /order/load`: 司机确认装货
*   `POST /order/arrive`: 司机确认送达
*   `POST /order/pay`: 货主支付运费

## 6. 环境配置

*   **Nacos 地址**: `127.0.0.1:8848` (Namespace: public)
*   **MySQL 地址**: `127.0.0.1:3306` (Root/Root)
*   **前端开发服务器**: `http://localhost:5173`

## 7. 编译与部署指南

### 7.1 前置要求
*   **JDK**: 17+
*   **Maven**: 3.9+ (建议使用项目内置或本地已安装版本)
*   **Node.js**: 16+ (推荐 18.x)
*   **Docker**: 支持 Docker Compose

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
1.  **编译打包**
    在项目根目录执行 Maven 打包命令（跳过测试）：
    ```bash
    # 使用系统 Maven
    mvn clean package -DskipTests
    
    # 或使用指定路径的 Maven (示例)
    /path/to/maven/bin/mvn clean package -DskipTests
    ```

2.  **启动服务**
    按顺序启动以下微服务（建议在不同终端窗口运行）：
    ```bash
    # 1. 启动网关服务 (Port: 9000)
    java -jar tms-gateway/target/tms-gateway-1.0.0-SNAPSHOT.jar

    # 2. 启动用户服务 (Port: 9001)
    java -jar tms-user/target/tms-user-1.0.0-SNAPSHOT.jar

    # 3. 启动订单服务 (Port: 9004)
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

## 8. 运维与支持 (Phase 3 规划)

### 8.1 API 管理
*   集成 **Knife4j** (增强版 Swagger)，实现美观的接口文档自动生成与在线调试。
*   规范：所有 Controller 与 DTO 需添加 Swagger 注解（`@Tag`, `@Operation`, `@Schema`）。

### 8.2 容器化与编排
*   **Docker**: 所有微服务提供 `Dockerfile`，支持一键构建镜像。
*   **Kubernetes (K8s)**:
    *   提供 Helm Chart 或 K8s YAML 配置文件。
    *   支持 ConfigMap 管理配置，Secret 管理敏感信息。
    *   利用 K8s Service 实现服务发现与负载均衡。

## 9. 需求分析与规划

详细的需求文档请参考 [REQUIREMENTS.md](./REQUIREMENTS.md)。
详细的任务列表与进度请参考 [TASKS.md](../../TASKS.md)。
详细的测试方案请参考 [TEST_PLAN.md](../qa/TEST_PLAN.md)。

## 10. 接口规范补充

### 10.1 通用响应格式
```json
{
  "code": 200, // 200:成功, 500:错误
  "msg": "操作成功",
  "data": { ... }
}
```

### 10.2 错误码定义
*   `200`: Success
*   `401`: Unauthorized
*   `403`: Forbidden
*   `500`: Internal Server Error
*   `1001`: 订单不存在
*   `1002`: 状态不正确
*   `1003`: 余额不足

