# Network Freight TMS - Development Tasks

## Phase 1: 核心流程闭环 (MVP) [Completed]

### 1.1 基础设施与框架搭建
- [x] Docker Compose 环境搭建 (MySQL, Nacos, Redis, MinIO)
- [x] 后端微服务工程结构搭建 (tms-gateway, tms-user, tms-order, tms-common, tms-finance)
- [x] 前端 Vue 3 + Vite + Element Plus 工程初始化
- [x] Nacos 注册中心与配置中心集成

### 1.2 用户体系
- [x] 用户实体设计与数据库表 (`t_user`)
- [x] 用户注册接口 (支持货主/司机)
- [x] 用户登录接口
- [x] 前端登录/注册页面实现
- [x] Pinia 用户状态管理

### 1.3 订单管理 (核心链路)
- [x] 订单实体设计与数据库表 (`t_order`)
- [x] 货主发布货源接口
- [x] 前端发布货源页面
- [x] 接单大厅接口 (查询待接单列表)
- [x] 前端接单大厅页面
- [x] 司机抢单接口 (状态流转: 待接单 -> 已接单)
- [x] 司机确认装货接口 (状态流转: 已接单 -> 运输中)
- [x] 司机确认送达接口 (状态流转: 运输中 -> 已送达)
- [x] 货主支付运费接口 (状态流转: 已送达 -> 已完成)
- [x] 订单列表查询 (支持按用户类型和状态过滤)
- [x] 前端订单列表页面 (我的运单/我的货源)

## Phase 2: 业务功能扩展 [In Progress]

### 2.1 车辆管理 (tms-user)
- [ ] 车辆实体设计 (`t_vehicle`)
- [ ] 车辆录入接口 (司机/车队长)
- [ ] 车辆资质审核接口 (管理员)
- [ ] 司机-车辆绑定关系管理
- [ ] 前端车辆管理页面

### 2.2 财务管理 (tms-finance)
- [ ] 钱包账户设计 (`t_wallet`)
- [ ] 交易流水记录设计 (`t_transaction`)
- [ ] 充值/提现接口 (模拟)
- [ ] 运费支付逻辑升级 (扣除余额、记录流水、平台抽成)
- [ ] 前端钱包管理页面

### 2.3 文件服务
- [x] MinIO 服务集成
- [x] 文件上传接口 (通用)
- [ ] 用户头像上传
- [ ] 电子回单上传 (司机送达时)

## Phase 3: 平台能力增强 [Pending]

### 3.1 安全与鉴权
- [ ] Spring Cloud Gateway 集成 (基础路由已完成，鉴权待开发)
- [ ] JWT Token 生成与解析
- [ ] 全局统一鉴权过滤器
- [ ] 前端 Axios 拦截器适配 JWT
- [ ] 密码加密存储 (BCrypt)

### 3.2 运输监控与评价
- [ ] 运输轨迹上报接口 (模拟 GPS)
- [ ] 轨迹展示 (前端地图组件集成)
- [ ] 异常上报流程
- [ ] 评价体系设计 (`t_evaluation`)
- [ ] 信用分计算逻辑

### 3.3 运维与优化
- [x] 统一日志收集 (AOP + Logback)
- [x] 接口文档 (Knife4j + Swagger) 集成
- [ ] Dockerfile 编写 (各微服务)
- [x] KubeSphere 容器平台部署 (v3.4.1)
- [x] Kubernetes 部署配置 (YAML/Helm)
- [x] CI/CD 流水线搭建 (基于 KubeSphere DevOps)

## Phase 4: 质量保障 (QA & Testing) [Pending]

### 4.1 单元测试 (Unit Testing)
- [x] 测试框架配置 (JUnit 5 + Mockito)
- [x] tms-user: 用户注册与登录逻辑测试
- [x] tms-order: 订单状态机流转逻辑测试
- [x] tms-finance: 资金结算逻辑测试

### 4.2 集成测试 (Integration Testing)
- [x] 核心接口 MockMvc 测试 (Controller层)
    - tms-user completed
    - tms-order completed
    - tms-finance completed
- [x] 数据库交互测试 (H2/Embedded Database)
    - tms-user Mapper completed
    - tms-order Mapper completed
    - tms-finance Mapper completed
- [x] 订单全流程集成测试 (发布->接单->送达->支付)
    - OrderLifecycleIntegrationTest in tms-order completed
    - Simulated full state machine transitions with H2

### 4.3 性能测试 (Performance Testing)
- [ ] 编写 JMeter/Gatling 压测脚本
- [ ] 抢单接口高并发压测 (目标 TPS > 500)
- [ ] 压测报告与性能调优

### 4.4 自动化测试 (Automated Testing)
- [ ] CI/CD 流水线集成测试自动化
    - [ ] GitHub Actions/Jenkins 测试阶段配置
    - [ ] 代码提交时自动触发单元测试
    - [ ] 合并请求时自动触发集成测试
    - [ ] 测试失败阻止合并
- [ ] 测试覆盖率配置与报告
    - [ ] JaCoCo 插件集成 (代码覆盖率工具)
    - [ ] 设置覆盖率阈值 (单元测试 > 80%, 集成测试 > 70%)
    - [ ] SonarQube 静态代码分析集成
    - [ ] 覆盖率报告自动生成与归档
- [ ] 自动化测试脚本与工具
    - [ ] Maven Surefire/Failsafe 插件配置
    - [ ] 测试环境自动部署脚本
    - [ ] 测试数据准备与清理脚本
    - [ ] API 自动化测试 (Postman/Newman 或 REST Assured)
- [ ] 测试结果通知与监控
    - [ ] 测试失败邮件/钉钉/Slack 通知
    - [ ] 测试报告可视化 (Allure Report)
    - [ ] 测试趋势分析与监控

### 4.5 浏览器自动化测试 (E2E Testing - Playwright)
- [ ] 测试框架搭建
    - [x] Playwright 框架选型 (已确定使用 Playwright)
    - [ ] Playwright 项目初始化与配置
    - [ ] playwright.config.ts 配置文件编写
    - [ ] 测试环境配置 (Chrome/Firefox/Edge)
    - [ ] 测试数据管理与 Mock 服务
    - [ ] 页面对象模型 (POM) 设计
    - [ ] Playwright Codegen 录制工具使用
- [ ] 货主端 E2E 测试
    - [ ] 用户注册与登录流程测试
    - [ ] 发布货源完整流程测试
    - [ ] 我的货源列表查看与筛选测试
    - [ ] 订单详情查看与状态跟踪测试
    - [ ] 运费支付流程测试
- [ ] 司机端 E2E 测试
    - [ ] 司机注册与登录流程测试
    - [ ] 接单大厅浏览与筛选测试
    - [ ] 抢单功能测试 (含并发抢单场景)
    - [ ] 确认装货流程测试
    - [ ] 确认送达流程测试
    - [ ] 我的运单列表查看测试
- [ ] 跨浏览器兼容性测试
    - [ ] Chromium 浏览器测试
    - [ ] Firefox 浏览器测试
    - [ ] WebKit 浏览器测试 (Safari)
    - [ ] 移动端模拟测试 (iPhone/Android)
- [ ] 视觉回归测试
    - [ ] Playwright 截图功能配置
    - [ ] 关键页面视觉回归测试
    - [ ] 响应式布局测试 (PC/Mobile)
    - [ ] 视觉差异对比工具集成
- [ ] 高级功能测试
    - [ ] 网络请求拦截与 Mock
    - [ ] API 响应验证
    - [ ] 多标签页操作测试
    - [ ] iFrame 嵌入内容测试
    - [ ] Shadow DOM 元素定位测试
- [ ] CI/CD 集成
    - [ ] 无头浏览器模式配置 (Headless Mode)
    - [ ] GitHub Actions 集成配置
    - [ ] Jenkins 集成配置
    - [ ] 测试报告生成 (HTML/JSON)
    - [ ] 失败截图与 Trace 自动保存
    - [ ] 测试结果通知配置
