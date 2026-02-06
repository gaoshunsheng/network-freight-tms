# 阿里云容器镜像服务 (ACR) 配置指南

为了实现自动化构建 Docker 镜像并部署到 Kubernetes，我们需要配置阿里云容器镜像服务。

## 1. 开通与创建实例

1.  登录 [阿里云容器镜像服务控制台](https://cr.console.aliyun.com/)。
2.  如果是首次使用，需设置**固定密码**（用于 `docker login`）。
3.  选择 **个人版实例** (免费) 或企业版实例。
4.  创建 **命名空间 (Namespace)**:
    *   建议名称: `tms_project` (与代码配置保持一致)
    *   *注意: 如果您使用了其他名称，请务必更新 `Jenkinsfile` 和 `.github/workflows/ci-cd.yml` 中的 `NAMESPACE` 变量。*

## 2. 获取访问凭证

您需要准备以下信息用于后续配置：
- **Registry 地址**: `crpi-wthkr9oul3l0b0il.cn-beijing.personal.cr.aliyuncs.com`
- **命名空间**: `tms_project`
- **用户名**: 您的阿里云账号全名 (e.g., `user@example.com`)
- **密码**: 您在第 1 步设置的固定密码

## 3. Kubernetes 配置 (用于拉取镜像)

为了让 Kubernetes 集群能从私有仓库拉取镜像，需要创建一个 Secret。

在终端执行以下命令 (替换为您自己的账号密码):

```bash
# 替换 <您的用户名> 和 <您的密码>
kubectl create secret docker-registry aliyun-acr-credential \
  --docker-server=crpi-wthkr9oul3l0b0il.cn-beijing.personal.cr.aliyuncs.com \
  --docker-username=<您的用户名> \
  --docker-password=<您的密码> \
  -n tms-dev
```

*注意: 我们的 Deployment YAML 中并未显式指定 `imagePullSecrets`，因为通常我们在 Default ServiceAccount 中 patch 这个 secret，或者镜像设为公开。为了安全起见，建议执行上述命令后，Patch 到默认服务账号:*

```bash
kubectl patch serviceaccount default -p '{"imagePullSecrets": [{"name": "aliyun-acr-credential"}]}' -n tms-dev
```

## 4. CI/CD 流水线配置

### 4.1 GitHub Actions
在 GitHub 仓库的 **Settings -> Secrets and variables -> Actions** 中添加:
- `ALIYUN_USERNAME`: 您的阿里云用户名
- `ALIYUN_PASSWORD`: 您的 Registry 固定密码

### 4.2 KubeSphere / Jenkins
在 KubeSphere 项目的 **配置 -> 保密字典** (或 DevOps 项目凭证) 中添加:
- **类型**: 账户凭证 (Username/Password)
- **ID**: `aliyun-acr-credential` (必须与 Jenkinsfile 中一致)
- **用户名/密码**: 输入您的阿里云 Registry 账号密码

## 5. 验证配置

1.  **本地验证**:
    ```bash
    docker login registry.cn-beijing.aliyuncs.com --username=<您的用户名>
    # 输入密码后显示 Login Succeeded
    ```
2.  **推送测试**:
    流水线运行后，您应该能在阿里云控制台的“镜像仓库”列表中看到 `tms-gateway`, `tms-user` 等仓库自动创建。
