# K8s Deployment Plan for Network Freight TMS

## 1. 概述
本通过 KubeSphere 容器平台将 TMS (Transport Management System) 微服务部署到 Kubernetes 集群。

## 2. 环境准备
- [x] KubeSphere v3.4.1 已安装 (Local K8s)
- [x] 命名空间规划: `tms-dev` (开发环境), `tms-prod` (生产环境)
- [ ] 镜像仓库: 阿里云容器镜像服务 (ACR) 或 Local Registry

## 3. 部署架构

### 3.1 基础设施 (Stateful Services)
建议在初期开发阶段使用 K8s 部署，生产环境建议使用云厂商托管服务。
- **MySQL**: Deployment + PVC (StorageClass: local-path)
- **Redis**: Deployment + PVC
- **Nacos**: StatefulSet (作为注册中心与配置中心)
- **MinIO**: Deployment + PVC (对象存储)

### 3.2 微服务 (Stateless Services)
所有微服务作为 Deployment 部署，配合 Service (ClusterIP) 暴露服务。
- `tms-gateway`: 网关服务 (NodePort 或 LoadBalancer 暴露外部访问)
- `tms-user`: 用户服务
- `tms-order`: 订单服务
- `tms-finance`: 财务服务
- `tms-common`: 公共服务

## 4. 实施步骤

### Phase 1: 基础设施容器化 [Completed]
1. [x] 编写 MySQL, Redis, Nacos, MinIO 的 K8s YAML 配置文件。
2. [x] 在 KubeSphere 中创建 `tms-dev` 项目 (Namespace `tms-dev` created via kubectl)。
3. [x] 部署上述基础组件并验证连通性 (All pods Running)。
4. [ ] 初始化数据库 SQL 脚本 (Pending manual or auto-init).

### Phase 2: 微服务容器化 [Completed]
1. [x] 为每个微服务编写 `Dockerfile` (Using generic `docker/backend/Dockerfile`).
2. [x] 编写 K8s YAML (Deployment, Service, ConfigMap).
3. [x] 配置 Nacos 地址为 K8s 集群内 DNS 地址 (Using Env Vars).
4. [x] 初始化数据库 (Schema applied).

## 5. 验证与访问
- **Gateway**: `kubectl port-forward svc/tms-gateway 9000:9000 -n tms-dev` -> http://localhost:9000
- **Nacos**: `kubectl port-forward svc/tms-nacos 8848:8848 -n tms-dev` -> http://localhost:8848/nacos
- **MinIO**: `kubectl port-forward svc/tms-minio 9001:9001 -n tms-dev` -> http://localhost:9001

### Phase 3: CI/CD 流水线 (KubeSphere DevOps)
1. 在项目根目录创建 `Jenkinsfile` (已完成)。
2. 在 KubeSphere 创建 DevOps 项目 (e.g., `tms-devops`)。
3. 创建凭证 (Credentials):
   - `aliyun-acr-credential`: 阿里云镜像仓库访问凭证 (Username/Password)。
   - `demo-kubeconfig`: KubeConfig 文件内容，用于部署到 K8s 集群。
4. 创建流水线 (Pipeline):
   - 选择 "Multibranch Pipeline" 或 "Pipeline"。
   - 关联 Git 仓库 (GitHub/GitLab)。
   - 脚本路径: `network-freight-tms/Jenkinsfile` (如果不在根目录需调整)。
5. 运行流水线并观察构建过程。

## 5. 配置清单 (ConfigMap/Secret)
- **Database Credentials**: 使用 K8s Secret 存储。
- **Application Config**: 优先使用 Nacos 管理，Nacos 连接信息通过环境变量注入。

## 6. 网络规划
- **Ingress/Gateway**: 使用 KubeSphere 项目网关暴露 `tms-gateway`。
- **Service Discovery**: K8s CoreDNS.

## 7. 监控与日志
- **Monitoring**: 利用 KubeSphere 内置 Prometheus + Grafana。
- **Logging**: 开启 KubeSphere 日志收集 (Elasticsearch)。
