# Network Freight TMS

<div align="center">

![Version](https://img.shields.io/badge/version-1.0.0--blue.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen.svg)
![Vue](https://img.shields.io/badge/Vue-3.0-42b883.svg)
![License](https://img.shields.io/badge/license-MIT-green.svg)

一个基于 Spring Cloud Alibaba 和 Vue 3 的网络货运平台（TMS）

[快速开始](#快速开始) • [功能特性](#功能特性) • [技术栈](#技术栈) • [文档](#文档) • [贡献](#贡献)

</div>

---

## 📖 项目简介

Network Freight TMS 是一个现代化的网络货运管理平台，旨在连接货主和司机，实现货源发布、订单调度、运输跟踪和运费支付的全流程数字化管理。

### 🎯 项目目标

- **连接货主与司机**: 提供高效的信息匹配平台
- **全流程数字化**: 从货源发布到运费支付的完整闭环
- **可扩展架构**: 微服务架构，支持业务快速迭代
- **高可用性**: 支持高并发访问，保障系统稳定

### ✨ 核心功能

#### 货主端
- 📦 发布货源信息
- 📋 查看我的货源
- 💰 支付运费
- 👤 管理个人信息

#### 司机端
- 🔍 浏览接单大厅
- 🚛 抢单接单
- 📦 确认装货
- 📍 确认送达
- 📊 查看我的运单

#### 平台功能
- 🔐 用户认证与授权
- 💳 钱包与财务管理
- 🚗 车辆管理
- 📁 文件上传服务
- 📊 订单状态追踪

---

## 🚀 功能特性

### Phase 1: 核心流程闭环 ✅
- [x] 用户注册与登录（货主/司机）
- [x] 货主发布货源
- [x] 司机接单大厅
- [x] 司机抢单
- [x] 司机确认装货
- [x] 司机确认送达
- [x] 货主支付运费
- [x] 订单状态管理
- [x] 订单列表查询

### Phase 2: 业务功能扩展 🔄
- [ ] 车辆管理
- [ ] 钱包与财务管理
- [ ] 文件服务完善

### Phase 3: 平台能力增强 ⏳
- [ ] JWT 认证与鉴权
- [ ] 运输轨迹监控
- [ ] 评价体系
- [ ] 性能优化

### Phase 4: 质量保障 ⏳
- [x] 单元测试
- [x] 集成测试
- [ ] E2E 测试（Playwright）
- [ ] 性能测试
- [ ] 自动化测试

---

## 🛠️ 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.4 | 应用框架 |
| Spring Cloud | 2023.0.1 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 阿里云微服务组件 |
| MyBatis Plus | 3.5.5 | ORM 框架 |
| Nacos | 2.3.2 | 服务注册与配置中心 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | 7.0 | 缓存数据库 |
| MinIO | Latest | 对象存储 |
| Knife4j | 4.5.0 | API 文档 |
| JUnit 5 | Latest | 单元测试框架 |
| H2 Database | Latest | 内存数据库（测试） |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.0 | 前端框架 |
| TypeScript | Latest | 编程语言 |
| Vite | Latest | 构建工具 |
| Element Plus | Latest | UI 组件库 |
| Pinia | Latest | 状态管理 |
| Vue Router | Latest | 路由管理 |
| Axios | Latest | HTTP 客户端 |
| Playwright | Latest | E2E 测试框架 |

### 基础设施

| 技术 | 版本 | 说明 |
|------|------|------|
| Docker | Latest | 容器化 |
| Docker Compose | Latest | 容器编排 |
| Kubernetes | Latest | 容器编排（KubeSphere v3.4.1） |
| GitHub Actions | Latest | CI/CD |
| Jenkins | Latest | CI/CD |
| Prometheus | Latest | 监控 |
| Grafana | Latest | 可视化 |

---

## 📦 系统架构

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

### 微服务模块

| 模块名称 | 端口 | 描述 | 状态 |
| :--- | :--- | :--- | :--- |
| `tms-gateway` | 9000 | 网关服务，负责路由转发和统一鉴权 | ✅ 已完成 |
| `tms-user` | 9001 | 用户服务，处理注册、登录、用户信息管理 | ✅ 已完成 |
| `tms-order` | 9004 | 订单服务，处理订单全生命周期管理 | ✅ 已完成 |
| `tms-finance` | 9002 | 财务服务，处理钱包、交易流水、支付 | ✅ 已完成 |
| `tms-common` | N/A | 公共模块，包含工具类、通用 DTO 和异常处理 | ✅ 已完成 |
| `tms-web` | 5173 | 前端 Web 应用 | ✅ 已完成 |

---

## 🏗️ 项目结构

```
network-freight-tms/
├── docs/                          # 项目文档
│   ├── specs/                      # 规格说明
│   │   ├── PROJECT_SPEC.md         # 项目规格文档
│   │   └── REQUIREMENTS.md        # 需求文档
│   ├── guides/                     # 开发指南
│   │   ├── GIT_WORKFLOW.md        # Git 工作流
│   │   ├── ALIYUN_ACR_SETUP.md   # 阿里云 ACR 配置
│   │   └── FREE_REGISTRY_GUIDE.md # 免费镜像仓库指南
│   ├── ops/                        # 运维文档
│   │   └── K8S_DEPLOY.md        # Kubernetes 部署指南
│   ├── qa/                         # 质量保障
│   │   └── TEST_PLAN.md          # 测试计划
│   └── plans/                      # 项目规划
│       └── 2026-02-05-network-freight-platform-mvp.md
├── k8s/                           # Kubernetes 配置
│   ├── infrastructure/             # 基础设施配置
│   └── microservices/             # 微服务配置
├── tms-common/                    # 公共模块
│   └── src/main/java/com/tms/common/
│       ├── aspect/                # AOP 切面
│       ├── config/                # 配置类
│       ├── core/                  # 核心类
│       └── exception/             # 异常处理
├── tms-gateway/                   # 网关服务
├── tms-user/                      # 用户服务
│   └── src/
│       ├── main/                  # 源代码
│       │   ├── java/
│       │   └── resources/
│       │       ├── sql/           # 数据库脚本
│       │       └── application.yml
│       └── test/                   # 测试代码
│           ├── java/
│           └── resources/
│               ├── application-test.yml
│               └── schema.sql
├── tms-order/                     # 订单服务
├── tms-finance/                   # 财务服务
├── tms-web/                       # 前端应用
│   ├── src/
│   │   ├── api/                  # API 接口
│   │   ├── assets/                # 静态资源
│   │   ├── components/            # 组件
│   │   ├── router/                # 路由
│   │   ├── store/                 # 状态管理
│   │   └── views/                 # 页面
│   ├── package.json
│   └── vite.config.ts
├── docker/                        # Docker 配置
│   ├── backend/
│   │   └── Dockerfile
│   └── frontend/
│       ├── Dockerfile
│       └── nginx.conf
├── docker-compose.yml              # Docker Compose 配置
├── pom.xml                        # Maven 父 POM
├── TASKS.md                       # 任务清单
└── README.md                      # 项目说明
```

---

## 🚀 快速开始

### 前置要求

- **JDK**: 17+
- **Maven**: 3.9+
- **Node.js**: 16+ (推荐 18.x)
- **Docker**: 支持 Docker Compose
- **kubectl**: Kubernetes 命令行工具（可选）

### 1. 克隆项目

```bash
git clone https://github.com/gaoshunsheng/network-freight-tms.git
cd network-freight-tms
```

### 2. 启动基础设施

确保 Docker 正在运行，然后启动基础设施服务：

```bash
docker-compose up -d
```

检查服务状态：

```bash
docker-compose ps
```

基础设施包括：
- MySQL 8.0 (端口: 3306)
- Nacos 2.3.2 (端口: 8848)
- Redis 7.0 (端口: 6379)
- MinIO (端口: 9000)

### 3. 启动后端服务

#### 3.1 编译打包

```bash
mvn clean package -DskipTests
```

#### 3.2 启动服务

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

### 4. 启动前端应用

```bash
cd tms-web

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

访问地址：[http://localhost:5173](http://localhost:5173)

### 5. 访问 API 文档

启动所有服务后，访问 Knife4j API 文档：

[http://localhost:9000/doc.html](http://localhost:9000/doc.html)

---

## 📚 文档

### 项目文档

- 📋 [项目规格文档](docs/specs/PROJECT_SPEC.md) - 项目架构、技术栈、API 接口等详细说明
- 📄 [需求文档](docs/specs/REQUIREMENTS.md) - 功能需求和非功能需求
- ✅ [任务清单](TASKS.md) - 开发任务列表和进度跟踪

### 开发指南

- 🌿 [Git 工作流](docs/guides/GIT_WORKFLOW.md) - 分支策略和提交规范
- 🐳 [阿里云 ACR 配置](docs/guides/ALIYUN_ACR_SETUP.md) - 阿里云容器镜像仓库配置
- 📦 [免费镜像仓库指南](docs/guides/FREE_REGISTRY_GUIDE.md) - 镜像仓库对比和选择

### 运维文档

- ☸️ [Kubernetes 部署指南](docs/ops/K8S_DEPLOY.md) - K8s 部署和运维指南

### 质量保障

- 🧪 [测试计划](docs/qa/TEST_PLAN.md) - 测试策略、测试用例、测试方法

### 项目规划

- 📅 [MVP 规划](docs/plans/2026-02-05-network-freight-platform-mvp.md) - 项目规划和路线图

---

## 🧪 测试

### 单元测试

```bash
# 运行所有单元测试
mvn test

# 运行指定模块测试
mvn test -pl tms-order

# 生成覆盖率报告
mvn clean test jacoco:report
```

### 集成测试

```bash
# 运行订单全流程集成测试
mvn test -Dtest=OrderLifecycleIntegrationTest
```

### E2E 测试 (Playwright)

```bash
cd tms-web

# 安装 Playwright
npm install -D @playwright/test
npx playwright install

# 运行 E2E 测试
npm run test:e2e
```

---

## 🐳 Docker 部署

### 构建镜像

```bash
# 构建所有服务镜像
./build-images.sh

# 或单独构建
docker build -t tms-gateway:latest -f docker/backend/Dockerfile tms-gateway/
```

### Kubernetes 部署

```bash
# 部署基础设施
kubectl apply -f k8s/infrastructure/

# 部署微服务
kubectl apply -f k8s/microservices/

# 查看 Pod 状态
kubectl get pods -n tms

# 查看日志
kubectl logs -f deployment/tms-order -n tms
```

---

## 🔧 常用命令

### 后端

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

### 前端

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

### Docker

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

### Kubernetes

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

---

## 🤝 贡献

我们欢迎所有形式的贡献！如果你有兴趣为 Network Freight TMS 做出贡献，请遵循以下步骤：

### 贡献流程

1. Fork 本仓库
2. 创建你的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交你的更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

### 代码规范

- 遵循 [Git 工作流](docs/guides/GIT_WORKFLOW.md) 规范
- 代码提交信息使用清晰、简洁的描述
- 提交前运行测试确保代码质量

### 报告问题

如果你发现了 bug 或有新的功能建议，请在 [GitHub Issues](https://github.com/gaoshunsheng/network-freight-tms/issues) 中提交。

---

## 📊 项目进度

### Phase 1: 核心流程闭环 (MVP) ✅
- [x] 基础设施与框架搭建
- [x] 用户体系
- [x] 订单管理

### Phase 2: 业务功能扩展 🔄
- [ ] 车辆管理
- [ ] 财务管理
- [ ] 文件服务

### Phase 3: 平台能力增强 ⏳
- [ ] 安全与鉴权
- [ ] 运输监控与评价
- [ ] 运维与优化

### Phase 4: 质量保障 ⏳
- [x] 单元测试
- [x] 集成测试
- [ ] 性能测试
- [ ] 自动化测试

详细任务列表请查看 [TASKS.md](TASKS.md)。

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

---

## 👥 联系方式

- **项目负责人**: [待填写]
- **技术支持**: [待填写]
- **问题反馈**: [GitHub Issues](https://github.com/gaoshunsheng/network-freight-tms/issues)

---

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者！

---

<div align="center">

**如果这个项目对你有帮助，请给我们一个 ⭐️**

Made with ❤️ by Network Freight TMS Team

</div>
