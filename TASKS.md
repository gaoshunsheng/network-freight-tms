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

## Phase 2: 业务功能扩展 [Pending]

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
- [ ] MinIO 服务集成
- [ ] 文件上传接口 (通用)
- [ ] 用户头像上传
- [ ] 电子回单上传 (司机送达时)

## Phase 3: 平台能力增强 [Pending]

### 3.1 安全与鉴权
- [ ] Spring Cloud Gateway 集成
- [ ] JWT Token 生成与解析
- [ ] 全局统一鉴权过滤器
- [ ] 前端 Axios 拦截器适配 JWT

### 3.2 运输监控与评价
- [ ] 运输轨迹上报接口 (模拟 GPS)
- [ ] 轨迹展示 (前端地图组件集成)
- [ ] 异常上报流程
- [ ] 评价体系设计 (`t_evaluation`)
- [ ] 信用分计算逻辑

### 3.3 运维与优化
- [ ] 统一日志收集 (ELK 或简单文件日志)
- [ ] 接口文档 (Knife4j + Swagger) 集成
- [ ] Dockerfile 编写 (各微服务)
- [x] KubeSphere 容器平台部署 (v3.4.1)
- [x] Kubernetes 部署配置 (YAML/Helm)
- [x] CI/CD 流水线搭建 (基于 KubeSphere DevOps)
