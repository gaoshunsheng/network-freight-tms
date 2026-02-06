# 免费镜像仓库方案指南

您提到的阿里云容器镜像服务 (ACR) 其实分为**个人版**和**企业版**。**个人版是永久免费的**，完全足够个人开发者或小团队使用。

如果您仍希望使用其他方案，以下是几种主流的免费替代方案：

## 方案 1: 阿里云 ACR 个人版 (推荐)
- **费用**: 免费
- **限制**: 命名空间上限 3 个，单仓库配额 300 个，无 SLA 保障。
- **优点**: 国内访问速度快，与阿里云 K8s 集成好。
- **配置**: 见 `ALIYUN_ACR_SETUP.md`。

## 方案 2: Docker Hub
- **费用**: 免费
- **限制**: 
  - 公有仓库 (Public): 无限数量，所有人可见。
  - 私有仓库 (Private): **仅限 1 个** (免费账户)。
  - 拉取频率限制: 匿名用户 100次/6小时，登录用户 200次/6小时。
- **优点**: 全球通用，Docker 默认支持。
- **缺点**: 国内拉取速度较慢（需配置加速器），私有仓库少。

### Docker Hub 配置修改
1. **GitHub Actions / Jenkinsfile**:
   - `REGISTRY`: `docker.io` (或者留空，默认为 docker.io)
   - `NAMESPACE`: 您的 Docker Hub 用户名
2. **K8s Secret**:
   ```bash
   kubectl create secret docker-registry docker-hub-cred \
     --docker-server=https://index.docker.io/v1/ \
     --docker-username=<您的DockerHub用户名> \
     --docker-password=<您的DockerHub密码> \
     -n tms-dev
   ```

## 方案 3: 本地私有仓库 (Local Registry)
- **费用**: 免费 (消耗本地资源)
- **原理**: 在 K8s 集群内运行一个 Registry 容器。
- **优点**: 速度最快，数据完全掌控，无网络依赖。
- **缺点**: 需自行维护存储，外部访问需配置 HTTPS 或信任非安全仓库。

### 部署步骤
1. **部署 Registry**:
   ```yaml
   apiVersion: apps/v1
   kind: Deployment
   metadata:
     name: registry
     namespace: tms-dev
   spec:
     replicas: 1
     selector:
       matchLabels:
         app: registry
     template:
       spec:
         containers:
         - name: registry
           image: registry:2
           ports:
           - containerPort: 5000
   ---
   apiVersion: v1
   kind: Service
   metadata:
     name: registry
     namespace: tms-dev
   spec:
     ports:
     - port: 5000
       targetPort: 5000
     selector:
       app: registry
   ```
2. **配置转发**: 使用 `kubectl port-forward` 或 NodePort 暴露给宿主机。
3. **推送地址**: `localhost:5000/tms-gateway:v1`

## 总结建议
- **如果您在国内**: 强烈建议继续使用 **阿里云 ACR 个人版**，它是免费的且速度最快。
- **如果您希望完全本地化**: 使用 **方案 3**，但配置稍微繁琐（涉及 Docker 信任非安全仓库配置）。
- **如果您在海外或不介意速度**: 使用 **Docker Hub**。
