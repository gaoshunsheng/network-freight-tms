# Network Freight TMS - Requirements Document

## Document Metadata
- **Version**: 2.0
- **Last Updated**: 2026-02-07
- **Status**: Active
- **Format**: User Story Driven with EARS Acceptance Criteria

---

## 1. Project Overview

### 1.1 Vision
构建一个连接货主与司机的网络货运平台，通过数字化手段实现车货匹配、运输监控和在线支付，解决传统物流信息不透明、调度效率低、运费结算繁琐等痛点。

### 1.2 Core Value Proposition
- **货主价值**: 快速找到可靠运力，实时监控运输过程，透明化费用结算
- **司机价值**: 获取稳定货源，简化接单流程，保障运费及时到账
- **平台价值**: 提升物流效率，降低交易成本，建立信用体系

### 1.3 Target Users
| Role | Description | Primary Goals |
|------|-------------|---------------|
| **货主** | 拥有货物运输需求的企业或个人 | 快速发布货源，找到可靠司机，监控运输过程 |
| **司机** | 拥有运输车辆，提供运输服务的个人或车队 | 获取稳定货源，简化接单流程，保障运费到账 |
| **车队长** | 管理多个司机和车辆的车队负责人 | 统一管理车队资源，优化调度效率 |
| **管理员** | 平台运营人员 | 审核资质，监管交易，处理异常 |

---

## 2. Phase 1: Core Business Flow (已完成)

### 2.1 User Registration and Authentication

#### US-1.1: Shipper Registration
**User Story**: 作为一个货主，我想要使用手机号注册账号，以便于开始使用平台发布货源。

**Acceptance Criteria** (EARS):
- **当**用户访问注册页面时，**如果**输入有效的手机号格式，**那么**系统应发送验证码到该手机号
- **当**用户输入正确的验证码时，**如果**密码强度符合要求（至少8位，包含字母和数字），**那么**系统应创建货主账号并自动登录
- **当**用户输入已注册的手机号时，**那么**系统应提示"该手机号已注册"
- **当**用户注册成功时，**那么**系统应初始化用户基础信息（昵称、头像为默认值）

**Business Rules**:
- 手机号格式：11位数字，以1开头
- 密码强度：8-20位，必须包含字母和数字
- 验证码有效期：5分钟
- 同一IP地址1小时内最多发送5次验证码

**Priority**: High
**Status**: Completed

---

#### US-1.2: Driver Registration
**User Story**: 作为一个司机，我想要使用手机号注册账号，以便于开始使用平台接单运输。

**Acceptance Criteria** (EARS):
- **当**用户访问司机注册页面时，**如果**输入有效的手机号格式，**那么**系统应发送验证码到该手机号
- **当**用户输入正确的验证码时，**如果**密码强度符合要求，**那么**系统应创建司机账号并自动登录
- **当**司机注册成功时，**那么**系统应标记用户角色为"司机"并初始化基础信息

**Business Rules**:
- 同 US-1.1 的手机号、密码、验证码规则
- 司机账号创建后，需在 Phase 2 完成车辆绑定才能接单

**Priority**: High
**Status**: Completed

---

#### US-1.3: User Login
**User Story**: 作为一个注册用户，我想要使用手机号和密码登录，以便于访问平台功能。

**Acceptance Criteria** (EARS):
- **当**用户输入正确的手机号和密码时，**那么**系统应生成 JWT Token 并返回给客户端
- **当**用户输入错误的密码时，**如果**连续失败5次，**那么**系统应锁定账号30分钟
- **当**用户登录成功时，**那么**系统应返回用户基本信息（ID、昵称、角色、头像）
- **当**用户登录成功时，**那么**系统应记录登录日志（时间、IP、设备信息）

**Business Rules**:
- JWT Token 有效期：7天
- 密码错误锁定：5次失败后锁定30分钟
- 支持记住登录状态（客户端存储 Token）

**Priority**: High
**Status**: Completed

---

### 2.2 Order Management

#### US-2.1: Publish Order (Shipper)
**User Story**: 作为一个货主，我想要发布货源信息，以便于司机能够看到并接单。

**Acceptance Criteria** (EARS):
- **当**货主填写完整的订单信息时，**如果**所有必填字段有效，**那么**系统应创建订单并设置状态为"待接单 (0)"
- **当**货主发布订单时，**那么**系统应记录发布时间、货主ID、订单号（自动生成）
- **当**订单发布成功时，**那么**系统应将订单推送到接单大厅供所有司机浏览
- **当**货主发布的运费金额小于0时，**那么**系统应提示"运费金额必须大于0"

**Required Fields**:
- 发货地（省市区 + 详细地址）
- 收货地（省市区 + 详细地址）
- 货物名称
- 货物重量（吨）
- 运费金额（元）
- 备注（可选）

**Business Rules**:
- 订单号格式：ORD + 时间戳 + 6位随机数（例：ORD202602071234567890）
- 订单状态机：0-待接单 → 1-已接单 → 2-运输中 → 3-已送达 → 4-已完成
- 货主可同时发布多个订单
- 订单发布后30分钟内可取消，之后需联系客服

**Priority**: High
**Status**: Completed

---

#### US-2.2: Browse Available Orders (Driver)
**User Story**: 作为一个司机，我想要浏览所有待接单的货源，以便于选择合适的订单进行运输。

**Acceptance Criteria** (EARS):
- **当**司机访问接单大厅时，**那么**系统应展示所有状态为"待接单 (0)"的订单
- **当**司机浏览订单列表时，**那么**系统应显示订单关键信息（发货地、收货地、货物名称、重量、运费、发布时间）
- **当**订单列表超过20条时，**那么**系统应支持分页展示（每页20条）
- **当**司机点击订单详情时，**那么**系统应显示完整订单信息（包括备注）

**Business Rules**:
- 默认按发布时间倒序排列
- 支持按发货地、收货地、运费范围筛选
- 订单列表实时更新（新发布的订单自动出现在列表中）

**Priority**: High
**Status**: Completed

---

#### US-2.3: Accept Order (Driver)
**User Story**: 作为一个司机，我想要接单待接单的货源，以便于开始运输服务。

**Acceptance Criteria** (EARS):
- **当**司机点击"接单"按钮时，**如果**订单状态为"待接单 (0)"，**那么**系统应将订单状态更新为"已接单 (1)"并记录司机ID
- **当**司机尝试接单时，**如果**订单已被其他司机接单，**那么**系统应提示"该订单已被接单"
- **当**司机接单成功时，**那么**系统应向货主发送接单通知（显示司机信息）
- **当**司机接单成功时，**那么**订单应从接单大厅移除并出现在司机的"我的运单"列表中

**Business Rules**:
- 使用分布式锁防止并发接单（Redis + Lua脚本）
- 同一时间司机最多只能接3个订单
- 接单后15分钟内可取消，之后需联系客服

**Priority**: High
**Status**: Completed

---

#### US-2.4: Load Cargo (Driver)
**User Story**: 作为一个司机，我想要确认装货，以便于通知货主我开始运输。

**Acceptance Criteria** (EARS):
- **当**司机点击"确认装货"按钮时，**如果**订单状态为"已接单 (1)"且当前司机是接单司机，**那么**系统应将订单状态更新为"运输中 (2)"
- **当**司机确认装货时，**那么**系统应记录装货时间
- **当**司机确认装货时，**那么**系统应向货主发送装货通知

**Business Rules**:
- 只有接单司机才能确认装货
- 装货确认后，订单进入运输状态

**Priority**: High
**Status**: Completed

---

#### US-2.5: Confirm Arrival (Driver)
**User Story**: 作为一个司机，我想要确认送达，以便于通知货主货物已到达目的地。

**Acceptance Criteria** (EARS):
- **当**司机点击"确认送达"按钮时，**如果**订单状态为"运输中 (2)"且当前司机是接单司机，**那么**系统应将订单状态更新为"已送达 (3)"
- **当**司机确认送达时，**那么**系统应记录送达时间
- **当**司机确认送达时，**那么**系统应向货主发送送达通知并提示进行支付

**Business Rules**:
- 只有接单司机才能确认送达
- 送达确认后，订单进入待支付状态

**Priority**: High
**Status**: Completed

---

#### US-2.6: Pay Freight (Shipper)
**User Story**: 作为一个货主，我想要支付运费，以便于完成订单并让司机收到款项。

**Acceptance Criteria** (EARS):
- **当**货主点击"支付运费"按钮时，**如果**订单状态为"已送达 (3)"且当前用户是货主，**那么**系统应将订单状态更新为"已完成 (4)"
- **当**货主支付运费时，**那么**系统应记录支付时间、支付金额
- **当**货主支付运费时，**那么**系统应向司机发送支付到账通知
- **当**货主支付运费时，**那么**系统应生成交易流水记录

**Business Rules**:
- 只有货主本人才能支付运费
- 支付金额必须等于订单运费金额
- 支付成功后，订单流程结束
- Phase 2 将实现平台抽成机制（5%服务费）

**Priority**: High
**Status**: Completed

---

### 2.3 Order Query and Filtering

#### US-3.1: My Orders (Shipper)
**User Story**: 作为一个货主，我想要查看我发布的所有订单，以便于管理我的货源。

**Acceptance Criteria** (EARS):
- **当**货主访问"我的货源"页面时，**那么**系统应展示该货主发布的所有订单
- **当**货主筛选订单时，**如果**选择状态筛选条件，**那么**系统应只显示符合该状态的订单
- **当**订单列表超过20条时，**那么**系统应支持分页展示（每页20条）
- **当**货主点击订单详情时，**那么**系统应显示完整订单信息和当前状态

**Business Rules**:
- 支持按状态筛选：待接单、已接单、运输中、已送达、已完成
- 默认按发布时间倒序排列
- 显示订单关键信息：订单号、发货地、收货地、货物名称、运费、状态、发布时间

**Priority**: High
**Status**: Completed

---

#### US-3.2: My Orders (Driver)
**User Story**: 作为一个司机，我想要查看我接单的所有订单，以便于管理我的运单。

**Acceptance Criteria** (EARS):
- **当**司机访问"我的运单"页面时，**那么**系统应展示该司机接单的所有订单
- **当**司机筛选订单时，**如果**选择状态筛选条件，**那么**系统应只显示符合该状态的订单
- **当**订单列表超过20条时，**那么**系统应支持分页展示（每页20条）
- **当**司机点击订单详情时，**那么**系统应显示完整订单信息和当前状态

**Business Rules**:
- 支持按状态筛选：已接单、运输中、已送达、已完成
- 默认按接单时间倒序排列
- 显示订单关键信息：订单号、发货地、收货地、货物名称、运费、状态、接单时间

**Priority**: High
**Status**: Completed

---

## 3. Phase 2: Business Function Extension (进行中)

### 3.1 Vehicle Management

#### US-4.1: Add Vehicle (Driver/Team Leader)
**User Story**: 作为一个司机，我想要添加我的车辆信息，以便于在接单时选择合适的车辆。

**Acceptance Criteria** (EARS):
- **当**司机填写完整的车辆信息时，**如果**所有必填字段有效，**那么**系统应创建车辆记录并设置状态为"待审核"
- **当**司机添加车辆时，**那么**系统应记录车辆归属司机ID
- **当**车辆添加成功时，**那么**系统应提示"车辆信息已提交，等待管理员审核"

**Required Fields**:
- 车牌号
- 车型（厢式货车、平板车、高栏车等）
- 载重（吨）
- 车长（米）
- 车宽（米）
- 车高（米）
- 行驶证照片（上传）
- 营运证照片（上传）

**Business Rules**:
- 车牌号格式：符合中国车牌号规范
- 车辆状态：待审核 → 已审核 → 已驳回
- 审核通过后才能用于接单
- 同一司机最多添加5辆车

**Priority**: High
**Status**: Pending

---

#### US-4.2: Audit Vehicle (Admin)
**User Story**: 作为一个管理员，我想要审核司机提交的车辆信息，以便于确保运力资质合规。

**Acceptance Criteria** (EARS):
- **当**管理员访问车辆审核列表时，**那么**系统应展示所有状态为"待审核"的车辆
- **当**管理员点击"审核通过"时，**那么**系统应将车辆状态更新为"已审核"
- **当**管理员点击"审核驳回"时，**如果**填写驳回原因，**那么**系统应将车辆状态更新为"已驳回"并通知司机
- **当**管理员审核车辆时，**那么**系统应记录审核人、审核时间、审核结果

**Business Rules**:
- 管理员需查看行驶证和营运证照片
- 驳回原因必填
- 审核通过后，车辆立即可用于接单
- 已驳回的车辆可重新提交审核

**Priority**: High
**Status**: Pending

---

#### US-4.3: Select Vehicle for Order (Driver)
**User Story**: 作为一个司机，我想要在接单时选择使用的车辆，以便于明确运输资源。

**Acceptance Criteria** (EARS):
- **当**司机接单时，**如果**该司机有已审核的车辆，**那么**系统应弹出车辆选择列表
- **当**司机选择车辆并确认接单时，**那么**系统应将车辆ID关联到订单
- **当**司机接单时，**如果**该司机没有已审核的车辆，**那么**系统应提示"请先添加并审核车辆"

**Business Rules**:
- 只能选择已审核状态的车辆
- 同一车辆同一时间只能用于一个订单
- 订单完成后，车辆释放可再次使用

**Priority**: High
**Status**: Pending

---

### 3.2 Financial Management

#### US-5.1: Create Wallet (System)
**User Story**: 作为一个系统，我想要为每个用户创建虚拟钱包，以便于管理资金流转。

**Acceptance Criteria** (EARS):
- **当**新用户注册成功时，**那么**系统应自动为该用户创建钱包账户
- **当**钱包创建成功时，**那么**系统应初始化余额为0
- **当**钱包创建成功时，**那么**系统应记录钱包ID、用户ID、创建时间

**Business Rules**:
- 每个用户只能有一个钱包
- 钱包ID格式：WAL + 用户ID + 时间戳
- 钱包余额不能为负数

**Priority**: High
**Status**: Pending

---

#### US-5.2: Query Wallet Balance (User)
**User Story**: 作为一个用户，我想要查看我的钱包余额，以便于了解可用资金。

**Acceptance Criteria** (EARS):
- **当**用户访问钱包页面时，**那么**系统应显示当前余额
- **当**用户查看余额时，**那么**系统应显示余额更新时间
- **当**用户查看余额时，**那么**系统应显示可用余额和冻结余额（如有）

**Business Rules**:
- 余额实时显示
- 支持余额变动通知（推送或短信）

**Priority**: High
**Status**: Pending

---

#### US-5.3: Recharge Wallet (User)
**User Story**: 作为一个用户，我想要充值到我的钱包，以便于支付运费。

**Acceptance Criteria** (EARS):
- **当**用户输入充值金额时，**如果**金额大于0且不超过单日充值限额（10000元），**那么**系统应跳转到支付页面
- **当**用户完成支付时，**那么**系统应增加钱包余额并记录充值流水
- **当**充值成功时，**那么**系统应发送充值成功通知

**Business Rules**:
- 单次充值限额：10000元
- 单日充值限额：50000元
- 充值方式：微信支付、支付宝（Phase 2 模拟）
- 充值流水记录：时间、金额、支付方式、交易号

**Priority**: High
**Status**: Pending

---

#### US-5.4: Withdraw Wallet (User)
**User Story**: 作为一个用户，我想要从我的钱包提现，以便于将资金转出到银行卡。

**Acceptance Criteria** (EARS):
- **当**用户输入提现金额时，**如果**金额大于0且不超过可用余额，**那么**系统应创建提现申请
- **当**用户提交提现申请时，**那么**系统应冻结对应金额并记录提现流水
- **当**提现申请创建成功时，**那么**系统应提示"提现申请已提交，预计1-3个工作日到账"

**Business Rules**:
- 单次提现限额：5000元
- 单日提现限额：20000元
- 提现手续费：0.1%（最低1元）
- 提现申请需管理员审核（Phase 3 自动化）
- 提现流水状态：待审核 → 处理中 → 已完成 / 已驳回

**Priority**: Medium
**Status**: Pending

---

#### US-5.5: Transaction Record (User)
**User Story**: 作为一个用户，我想要查看我的交易流水，以便于了解资金变动历史。

**Acceptance Criteria** (EARS):
- **当**用户访问交易流水页面时，**那么**系统应展示该用户的所有交易记录
- **当**用户筛选交易记录时，**如果**选择交易类型筛选条件，**那么**系统应只显示符合该类型的交易
- **当**交易记录超过20条时，**那么**系统应支持分页展示（每页20条）

**Business Rules**:
- 交易类型：充值、提现、运费收入、运费支出、服务费
- 默认按时间倒序排列
- 显示交易关键信息：时间、类型、金额、余额变动、状态

**Priority**: Medium
**Status**: Pending

---

#### US-5.6: Platform Commission (System)
**User Story**: 作为一个系统，我想要在运费支付时自动扣除平台服务费，以便于获得平台收入。

**Acceptance Criteria** (EARS):
- **当**货主支付运费时，**那么**系统应自动计算并扣除5%的服务费
- **当**服务费扣除时，**那么**系统应将剩余95%金额转入司机钱包
- **当**服务费扣除时，**那么**系统应记录服务费流水

**Business Rules**:
- 服务费比例：5%
- 服务费计算方式：运费金额 × 5%
- 服务费收入归入平台账户
- 交易流水记录：运费总额、服务费、司机实收

**Priority**: High
**Status**: Pending

---

## 4. Phase 3: Platform Capability Enhancement (待开发)

### 4.1 Transport Process Enhancement

#### US-6.1: Upload Electronic Receipt (Driver)
**User Story**: 作为一个司机，我想要在确认送达时上传电子回单，以便于提供运输凭证。

**Acceptance Criteria** (EARS):
- **当**司机点击"确认送达"按钮时，**如果**未上传回单照片，**那么**系统应提示"请先上传回单照片"
- **当**司机上传回单照片时，**那么**系统应将照片上传到 MinIO 对象存储
- **当**回单上传成功时，**那么**系统应返回文件URL并关联到订单
- **当**司机确认送达时，**如果**已上传回单照片，**那么**系统应将订单状态更新为"已送达 (3)"

**Business Rules**:
- 回单照片格式：JPG、PNG、PDF
- 回单照片大小：不超过10MB
- 回单照片数量：1-5张
- 回单照片存储路径：/receipts/{year}/{month}/{order_id}/
- 支持预览和下载回单照片

**Priority**: High
**Status**: Pending

---

#### US-6.2: Real-time Location Tracking (Driver)
**User Story**: 作为一个司机，我想要在运输过程中上报GPS位置，以便于货主实时查看车辆轨迹。

**Acceptance Criteria** (EARS):
- **当**司机进入运输状态时，**那么**系统应启动位置上报服务
- **当**司机上报位置时，**如果**订单状态为"运输中 (2)"，**那么**系统应记录GPS坐标和时间
- **当**位置上报间隔达到5分钟时，**那么**系统应自动上报当前位置
- **当**订单状态变为"已送达 (3)"时，**那么**系统应停止位置上报

**Business Rules**:
- 位置上报间隔：5分钟
- GPS坐标格式：经度、纬度
- 位置数据存储：Redis（实时）+ MySQL（历史）
- 支持手动上报位置

**Priority**: Medium
**Status**: Pending

---

#### US-6.3: View Vehicle Trajectory (Shipper)
**User Story**: 作为一个货主，我想要查看运输车辆的实时轨迹，以便于了解货物运输进度。

**Acceptance Criteria** (EARS):
- **当**货主访问订单详情页时，**如果**订单状态为"运输中 (2)"，**那么**系统应显示车辆实时位置
- **当**货主查看轨迹时，**那么**系统应在地图上绘制车辆行驶路线
- **当**货主查看轨迹时，**那么**系统应显示当前位置、出发时间、预计到达时间

**Business Rules**:
- 地图服务：高德地图 API 或 百度地图 API
- 轨迹点数量：最近24小时内的所有位置点
- 轨迹刷新频率：每1分钟自动刷新
- 支持轨迹回放功能

**Priority**: Medium
**Status**: Pending

---

#### US-6.4: Report Exception (Driver)
**User Story**: 作为一个司机，我想要在运输途中上报异常情况，以便于平台及时介入处理。

**Acceptance Criteria** (EARS):
- **当**司机点击"上报异常"按钮时，**那么**系统应弹出异常类型选择列表
- **当**司机选择异常类型并填写描述时，**那么**系统应创建异常记录并通知管理员
- **当**异常上报成功时，**那么**系统应向货主发送异常通知

**Exception Types**:
- 车辆故障
- 严重堵车
- 货物损坏
- 交通事故
- 其他（需填写描述）

**Business Rules**:
- 异常记录包含：订单ID、司机ID、异常类型、异常描述、上报时间、位置
- 异常状态：待处理 → 处理中 → 已解决
- 管理员需在30分钟内响应异常
- 支持上传异常现场照片

**Priority**: Medium
**Status**: Pending

---

### 4.2 Security and Authentication

#### US-7.1: Gateway Authentication (System)
**User Story**: 作为一个系统，我想要在网关层统一鉴权，以便于保护所有API接口。

**Acceptance Criteria** (EARS):
- **当**客户端请求API接口时，**如果**请求头不包含有效的JWT Token，**那么**网关应返回401未授权错误
- **当**客户端请求API接口时，**如果**JWT Token已过期，**那么**网关应返回401未授权错误并提示"Token已过期"
- **当**客户端请求API接口时，**如果**JWT Token有效，**那么**网关应将用户信息注入到请求头并转发到目标服务

**Business Rules**:
- JWT Token格式：Bearer {token}
- Token过期时间：7天
- Token刷新机制：支持刷新Token
- 公开接口（如登录、注册）无需鉴权

**Priority**: High
**Status**: Pending

---

#### US-7.2: RBAC Permission Control (System)
**User Story**: 作为一个系统，我想要实现基于角色的权限控制，以便于防止越权访问。

**Acceptance Criteria** (EARS):
- **当**司机A尝试查看司机B的订单时，**那么**系统应返回403禁止访问错误
- **当**货主A尝试查看货主B的订单时，**那么**系统应返回403禁止访问错误
- **当**普通用户尝试访问管理员接口时，**那么**系统应返回403禁止访问错误

**Business Rules**:
- 角色定义：货主、司机、车队长、管理员
- 权限粒度：接口级别
- 权限校验位置：服务层（业务逻辑层）
- 支持权限继承（车队长继承司机权限）

**Priority**: High
**Status**: Pending

---

#### US-7.3: Real-name Authentication (Driver)
**User Story**: 作为一个平台，我想要对司机进行实名认证，以便于确保运力真实性。

**Acceptance Criteria** (EARS):
- **当**司机提交实名认证信息时，**如果**上传了身份证和驾驶证照片，**那么**系统应调用第三方实人认证API进行核验
- **当**第三方API返回认证成功时，**那么**系统应标记司机为"已认证"
- **当**第三方API返回认证失败时，**那么**系统应标记司机为"认证失败"并提示原因

**Required Fields**:
- 真实姓名
- 身份证号
- 身份证照片（正面、反面）
- 驾驶证照片（正本、副本）

**Business Rules**:
- 第三方服务：阿里云实人认证
- 认证状态：待认证 → 已认证 / 认证失败
- 认证失败的司机可重新提交
- 已认证的司机才能接单

**Priority**: High
**Status**: Pending

---

### 4.3 Rating System

#### US-8.1: Rate Driver (Shipper)
**User Story**: 作为一个货主，我想要对司机服务进行评价，以便于分享我的使用体验。

**Acceptance Criteria** (EARS):
- **当**订单状态为"已完成 (4)"时，**如果**货主未评价，**那么**系统应提示"请对司机服务进行评价"
- **当**货主提交评价时，**那么**系统应记录评分、评价内容、评价时间
- **当**评价提交成功时，**那么**系统应更新司机的信用分

**Rating Dimensions**:
- 服务态度（1-5星）
- 准时送达（1-5星）
- 货物安全（1-5星）
- 沟通效率（1-5星）
- 总体评价（1-5星）

**Business Rules**:
- 评价有效期：订单完成后7天内
- 评价内容：必填，10-500字
- 信用分计算：基于评价星级加权平均
- 支持匿名评价

**Priority**: Medium
**Status**: Pending

---

#### US-8.2: Rate Shipper (Driver)
**User Story**: 作为一个司机，我想要对货主结算速度进行评价，以便于分享我的使用体验。

**Acceptance Criteria** (EARS):
- **当**订单状态为"已完成 (4)"时，**如果**司机未评价，**那么**系统应提示"请对货主进行评价"
- **当**司机提交评价时，**那么**系统应记录评分、评价内容、评价时间
- **当**评价提交成功时，**那么**系统应更新货主的信用分

**Rating Dimensions**:
- 结算速度（1-5星）
- 沟通效率（1-5星）
- 配合度（1-5星）
- 总体评价（1-5星）

**Business Rules**:
- 同 US-8.1 的评价有效期、内容要求
- 信用分计算：基于评价星级加权平均

**Priority**: Medium
**Status**: Pending

---

#### US-8.3: Credit Score Calculation (System)
**User Story**: 作为一个系统，我想要基于评价数据计算用户信用分，以便于建立信用体系。

**Acceptance Criteria** (EARS):
- **当**用户收到新评价时，**那么**系统应重新计算该用户的信用分
- **当**信用分更新时，**那么**系统应记录信用分变化历史
- **当**信用分低于60分时，**那么**系统应限制该用户的部分功能（如接单、发布订单）

**Business Rules**:
- 信用分范围：0-100分
- 初始信用分：80分
- 信用分计算公式：加权平均星级 × 20
- 信用分影响：
  - 90-100分：优先派单、优先展示货源
  - 80-89分：正常功能
  - 60-79分：限制每日接单数量
  - 0-59分：禁止接单、禁止发布订单

**Priority**: Medium
**Status**: Pending

---

## 5. Non-Functional Requirements

### 5.1 Performance Requirements

#### NFR-1: Concurrency Handling
**Requirement**: 核心抢单接口需支持至少 500 TPS，且在高并发场景下保证数据一致性（无超卖）。

**Acceptance Criteria** (EARS):
- **当**500个并发用户同时抢单时，**那么**系统应正确处理所有请求且无超卖
- **当**并发抢单发生时，**那么**系统应使用分布式锁（Redis + Lua）保证原子性
- **当**并发压力超过500 TPS时，**那么**系统应触发限流机制并返回503错误

**Measurement**:
- 使用 JMeter 进行压力测试
- 监控指标：TPS、响应时间、错误率
- 目标：TPS ≥ 500，错误率 < 0.1%

**Priority**: High
**Status**: Pending

---

#### NFR-2: Response Time
**Requirement**: API响应时间（P99）< 200ms，页面加载时间（首屏）< 1.5s。

**Acceptance Criteria** (EARS):
- **当**客户端请求API接口时，**那么**99%的请求应在200ms内返回响应
- **当**用户访问页面时，**那么**首屏加载时间应小于1.5秒

**Measurement**:
- 使用 APM 工具（如 SkyWalking）监控API响应时间
- 使用 Lighthouse 监测页面加载性能
- 目标：P99 < 200ms，首屏 < 1.5s

**Priority**: High
**Status**: Pending

---

#### NFR-3: Data Volume
**Requirement**: 支持单日订单量10万+，数据库需考虑分库分表或归档策略。

**Acceptance Criteria** (EARS):
- **当**单日订单量达到10万时，**那么**系统应稳定运行且性能无明显下降
- **当**订单表数据量超过1000万时，**那么**系统应自动触发数据归档

**Measurement**:
- 使用 ShardingSphere 实现分库分表
- 归档策略：6个月前的订单数据归档到历史库
- 目标：支持单日10万订单，总数据量1亿+

**Priority**: Medium
**Status**: Pending

---

### 5.2 Security Requirements

#### NFR-4: Data Encryption
**Requirement**: 用户密码使用BCrypt或Argon2进行哈希存储，敏感信息脱敏存储，全站启用HTTPS。

**Acceptance Criteria** (EARS):
- **当**用户注册或修改密码时，**那么**系统应使用BCrypt加密存储
- **当**系统存储敏感信息（身份证号、手机号）时，**那么**应进行脱敏处理（如：138****1234）
- **当**客户端访问系统时，**那么**所有请求必须通过HTTPS协议

**Implementation**:
- 密码加密：BCrypt (cost factor = 10)
- 敏感信息脱敏：自定义脱敏注解
- HTTPS：配置SSL证书，强制HTTPS跳转

**Priority**: High
**Status**: Pending

---

#### NFR-5: Authentication and Authorization
**Requirement**: 基于JWT的无状态认证，严格的RBAC权限控制。

**Acceptance Criteria** (EARS):
- **当**用户登录成功时，**那么**系统应生成JWT Token
- **当**用户访问受保护资源时，**如果**Token无效，**那么**系统应返回401错误
- **当**用户尝试越权访问时，**那么**系统应返回403错误

**Implementation**:
- JWT：使用 jjwt 库生成和验证Token
- RBAC：基于Spring Security实现
- 权限注解：@PreAuthorize("hasRole('ADMIN')")

**Priority**: High
**Status**: Pending

---

#### NFR-6: Defense Mechanisms
**Requirement**: API限流与熔断（Sentinel），防SQL注入、XSS、CSRF攻击。

**Acceptance Criteria** (EARS):
- **当**API请求超过限流阈值时，**那么**系统应触发限流并返回429错误
- **当**依赖服务不可用时，**那么**系统应触发熔断并返回降级响应
- **当**检测到SQL注入、XSS、CSRF攻击时，**那么**系统应拦截请求并记录日志

**Implementation**:
- 限流熔断：Alibaba Sentinel
- SQL注入防护：MyBatis预编译
- XSS防护：输入过滤 + 输出转义
- CSRF防护：Token验证

**Priority**: High
**Status**: Pending

---

### 5.3 Reliability and Availability

#### NFR-7: High Availability
**Requirement**: 核心服务（Gateway, Order, User）需支持集群部署，无单点故障。

**Acceptance Criteria** (EARS):
- **当**任一服务实例宕机时，**那么**系统应自动切换到其他实例
- **当**服务集群部署时，**那么**应使用Nginx或Kubernetes Service实现负载均衡

**Implementation**:
- 集群部署：Docker + Kubernetes
- 负载均衡：Nginx / K8s Service
- 健康检查：Spring Boot Actuator

**Priority**: High
**Status**: Pending

---

#### NFR-8: Data Persistence
**Requirement**: MySQL主从复制，定期全量备份 + Binlog增量备份。

**Acceptance Criteria** (EARS):
- **当**主库发生故障时，**那么**从库应自动提升为主库
- **当**数据丢失时，**那么**应能通过备份恢复数据

**Implementation**:
- 主从复制：MySQL Replication
- 全量备份：每天凌晨2点执行
- 增量备份：实时备份Binlog
- 备份存储：异地备份（阿里云OSS）

**Priority**: High
**Status**: Pending

---

#### NFR-9: Fault Tolerance
**Requirement**: 依赖服务不可用时，系统应具备降级能力。

**Acceptance Criteria** (EARS):
- **当**支付网关不可用时，**那么**系统应暂停支付功能并提示用户稍后再试
- **当**地图API不可用时，**那么**系统应隐藏地图功能但不影响其他功能

**Implementation**:
- 降级策略：Hystrix / Sentinel
- 熔断规则：失败率 > 50% 触发熔断
- 降级响应：返回友好提示

**Priority**: Medium
**Status**: Pending

---

### 5.4 Maintainability

#### NFR-10: Logging Standard
**Requirement**: 统一日志格式，包含TraceID以支持全链路追踪。

**Acceptance Criteria** (EARS):
- **当**系统记录日志时，**那么**日志格式应包含：时间、级别、TraceID、类名、方法名、消息
- **当**请求进入系统时，**那么**应生成唯一TraceID并传递到所有下游服务

**Implementation**:
- 日志框架：Logback + SLF4J
- TraceID：使用 Spring Cloud Sleuth
- 日志收集：ELK Stack

**Priority**: Medium
**Status**: Pending

---

#### NFR-11: Code Standards
**Requirement**: 遵循阿里巴巴Java开发手册，前端遵循Vue 3风格指南。

**Acceptance Criteria** (EARS):
- **当**编写Java代码时，**那么**应遵循阿里巴巴Java开发手册规范
- **当**编写Vue代码时，**那么**应遵循Vue 3官方风格指南

**Implementation**:
- 后端：Checkstyle + SpotBugs
- 前端：ESLint + Prettier
- 代码审查：Git Hooks（Husky）

**Priority**: Medium
**Status**: Pending

---

#### NFR-12: Documentation
**Requirement**: 保持API文档（Swagger/OpenAPI）与代码同步更新。

**Acceptance Criteria** (EARS):
- **当**开发新API接口时，**那么**应同步更新Swagger注解
- **当**修改API接口时，**那么**应同步更新Swagger文档

**Implementation**:
- API文档：Knife4j 4.5.0
- 文档同步：集成到CI/CD流程
- 文档访问：http://{gateway}/doc.html

**Priority**: Medium
**Status**: Pending

---

### 5.5 Scalability

#### NFR-13: Microservices Architecture
**Requirement**: 各业务模块低耦合，支持独立扩容。

**Acceptance Criteria** (EARS):
- **当**订单服务负载过高时，**那么**应能独立扩容订单服务实例
- **当**新增业务模块时，**那么**应能独立部署而不影响现有服务

**Implementation**:
- 微服务拆分：按业务领域拆分
- 服务通信：OpenFeign
- 配置中心：Nacos Config

**Priority**: Medium
**Status**: Pending

---

#### NFR-14: Middleware Decoupling
**Requirement**: 使用消息队列解耦耗时操作。

**Acceptance Criteria** (EARS):
- **当**支付成功后，**那么**系统应异步发送通知和计算积分
- **当**用户注册成功后，**那么**系统应异步发送欢迎短信

**Implementation**:
- 消息队列：RocketMQ / Kafka
- 消息模式：发布订阅
- 消息可靠性：事务消息 + 幂等性

**Priority**: Medium
**Status**: Pending

---

## 6. Appendix

### 6.1 Terminology

| Term | Description |
|------|-------------|
| **货主** | 拥有货物运输需求的企业或个人 |
| **司机** | 拥有运输车辆，提供运输服务的个人或车队 |
| **车队长** | 管理多个司机和车辆的车队负责人 |
| **管理员** | 平台运营人员，负责审核、监管和处理异常 |
| **订单** | 货主发布的运输需求 |
| **接单** | 司机接受订单的过程 |
| **抢单** | 多个司机同时竞争接单的场景 |
| **运费** | 货主支付给司机的运输费用 |
| **服务费** | 平台收取的佣金（5%） |
| **钱包** | 用户的虚拟账户，用于资金管理 |
| **信用分** | 基于评价数据计算的用户信用评分 |
| **回单** | 运输完成后司机上传的凭证照片 |
| **轨迹** | 车辆运输过程中的GPS位置记录 |

### 6.2 Order State Machine

```
[待接单 (0)] --接单--> [已接单 (1)] --确认装货--> [运输中 (2)]
    ^                                            |
    |                                            v
[已取消 (5)] <---取消--- [已送达 (3)] --确认送达--+
                              |
                              v
                         [已完成 (4)] <---支付--- [货主]
```

**State Transitions**:
- 0 → 1: 司机接单
- 1 → 2: 司机确认装货
- 2 → 3: 司机确认送达
- 3 → 4: 货主支付运费
- 0 → 5: 货主取消订单（30分钟内）
- 1 → 5: 司机取消订单（15分钟内）

### 6.3 EARS Notation Reference

EARS (Easy Approach to Requirements Syntax) 是一种结构化的需求编写方法，使用以下模式：

| Pattern | Description | Example |
|---------|-------------|---------|
| **When... Then...** | 事件驱动的需求 | 当用户点击登录按钮时，系统应验证用户名和密码 |
| **When... If... Then...** | 带条件的事件驱动需求 | 当用户提交订单时，如果库存充足，那么系统应创建订单 |
| **Where...** | 系统状态需求 | 系统应保持高可用性，无单点故障 |
| **If... Then...** | 条件需求 | 如果用户未登录，那么系统应跳转到登录页面 |

### 6.4 User Story Template

```
作为一个 <角色>，
我想要 <功能>，
以便于 <价值>。
```

### 6.5 Acceptance Criteria Template

```
**当** <条件> 时，**那么** <系统行为>。
**当** <条件> 时，**如果** <前置条件>，**那么** <系统行为>。
```

---

## Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-02-07 | AI Assistant | Initial version |
| 2.0 | 2026-02-07 | AI Assistant | Rewritten using User Story Driven approach with EARS acceptance criteria |

---

## Related Documents

- [PROJECT_SPEC.md](./PROJECT_SPEC.md) - Project Technical Specification
- [TEST_PLAN.md](../qa/TEST_PLAN.md) - Test Plan
- [TASKS.md](../../TASKS.md) - Development Tasks
- [README.md](../../README.md) - Project Overview
