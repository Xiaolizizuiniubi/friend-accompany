# 项目结构总结

## 完整的项目文件列表

```
friend-accompany/
├── pom.xml                           # 父项目POM文件
├── README.md                         # 项目说明文档
├── DEVELOPER_GUIDE.md               # 开发者指南
├── CLAUDE.md                         # 项目规范（已提供）
├── .gitignore                        # Git忽略文件
├── start-all.sh                      # Linux/Mac启动脚本
├── start-all.bat                     # Windows启动脚本
│
├── sql/
│   └── init.sql                      # 数据库初始化脚本（创建表）
│
├── companion-common/                 # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/companion/common/
│       ├── result/
│       │   └── R.java               # 统一返回结果类
│       ├── exception/
│       │   ├── GlobalExceptionHandler.java    # 全局异常处理器
│       │   └── BizException.java              # 业务异常类
│       ├── jwt/
│       │   └── JwtUtil.java         # JWT工具类
│       ├── constant/
│       │   └── Constants.java       # 常量类（性别、角色、状态等）
│       └── entity/
│           └── User.java            # 用户实体
│
├── companion-user/                   # 用户服务模块（端口8081）
│   ├── pom.xml
│   ├── src/main/java/com/companion/user/
│   │   ├── CompanionUserApplication.java     # 启动类
│   │   ├── controller/
│   │   │   └── UserController.java           # 用户请求处理
│   │   ├── service/
│   │   │   ├── UserService.java              # 用户业务接口
│   │   │   └── impl/
│   │   │       └── UserServiceImpl.java       # 用户业务实现
│   │   ├── mapper/
│   │   │   └── UserMapper.java               # 用户数据访问
│   │   └── dto/
│   │       ├── RegisterRequest.java          # 注册请求DTO
│   │       ├── LoginRequest.java             # 登录请求DTO
│   │       └── UserResponse.java             # 用户响应DTO
│   └── src/main/resources/
│       └── application.yml           # 用户服务配置
│
├── companion-order/                  # 订单服务模块（端口8082）
│   ├── pom.xml
│   ├── src/main/java/com/companion/order/
│   │   └── CompanionOrderApplication.java    # 启动类
│   └── src/main/resources/
│       └── application.yml           # 订单服务配置
│
├── companion-payment/                # 支付服务模块（端口8083）
│   ├── pom.xml
│   ├── src/main/java/com/companion/payment/
│   │   └── CompanionPaymentApplication.java  # 启动类
│   └── src/main/resources/
│       └── application.yml           # 支付服务配置
│
└── companion-gateway/                # API网关模块（端口8080）
    ├── pom.xml
    ├── src/main/java/com/companion/gateway/
    │   └── CompanionGatewayApplication.java  # 启动类
    └── src/main/resources/
        └── application.yml            # 网关配置
```

## 核心模块说明

### 1. companion-common（公共模块）

**包含内容**：
- `R<T>` - 统一返回结果类（200成功、400失败、401未授权、403禁止访问、500错误）
- `GlobalExceptionHandler` - 全局异常处理器（处理BizException、参数校验、运行时异常）
- `BizException` - 业务异常（带错误码和消息）
- `JwtUtil` - JWT工具类（生成、验证、解析token，获取用户信息）
- `Constants` - 常量接口（性别、角色、订单状态、支付状态等）
- `User` - 用户实体（包含所有用户字段，支持逻辑删除和时间自填充）

**依赖**：
- Spring Boot Web、Validation、Data Redis
- MyBatis-Plus
- JWT (JJWT)
- FastJSON

### 2. companion-user（用户服务，8081）

**核心功能**：
- 用户注册（校验购买者必须是女性）
- 用户登录（返回JWT token）
- 获取用户信息
- 更新用户信息
- 修改密码
- 用户查询

**API端点**：
```
POST   /api/v1/users/register                   - 注册
POST   /api/v1/users/login                      - 登录
GET    /api/v1/users/{userId}                   - 获取用户
GET    /api/v1/users/profile                    - 获取当前用户
PUT    /api/v1/users/{userId}                   - 更新用户
POST   /api/v1/users/{userId}/change-password   - 修改密码
GET    /api/v1/users/search/username/{username} - 按用户名查询
```

**主要类**：
- `UserService/UserServiceImpl` - 业务逻辑
- `UserMapper` - 数据访问（继承BaseMapper）
- `UserController` - 请求处理
- DTOs - RegisterRequest, LoginRequest, UserResponse

**特性**：
- 密码BCrypt加密
- JWT token生成和验证
- 参数校验
- 事务管理
- 业务异常处理

### 3. companion-gateway（API网关，8080）

**功能**：
- 统一入口（所有请求到8080）
- 路由分发到各微服务
- 负载均衡
- 限流控制

**路由配置**：
```
/api/v1/users/**     → http://localhost:8081 (用户服务)
/api/v1/orders/**    → http://localhost:8082 (订单服务)
/api/v1/payments/**  → http://localhost:8083 (支付服务)
```

### 4. companion-order & companion-payment

框架已准备，可按照companion-user的模式扩展。

## 已实现的核心特性

### ✅ 用户相关
- [x] 用户注册（带业务规则验证）
- [x] 用户登录（JWT认证）
- [x] 用户信息管理（CRUD）
- [x] 密码加密存储和修改
- [x] 流畅的异常处理

### ✅ 基础设施
- [x] 统一返回结果格式
- [x] 全局异常处理
- [x] JWT认证工具
- [x] 常量管理
- [x] 数据库初始化脚本

### ✅ 项目结构
- [x] 多模块Maven项目
- [x] 微服务架构
- [x] API网关集成
- [x] 完整的配置管理

## 技术亮点

1. **规范的返回格式** - 统一的R类确保API返回一致
2. **全局异常处理** - @ControllerAdvice处理所有异常
3. **安全的认证** - JWT + BCrypt密码加密
4. **清晰的分层** - Controller → Service → Mapper的标准分层
5. **丰富的常量** - Constants接口管理所有业务常量
6. **完整的验证** - Jakarta Validation进行参数校验
7. **时间自填充** - @TableField(fill=FieldFill.INSERT_UPDATE)自动管理时间
8. **逻辑删除** - @TableLogic实现软删除

## 快速开始

### 1. 初始化数据库
```bash
mysql -u root -p companion_db < sql/init.sql
```

### 2. 编译项目
```bash
mvn clean package
```

### 3. 启动服务
```bash
# Linux/Mac
bash start-all.sh

# Windows
start-all.bat

# 或手动启动
java -jar companion-user/target/companion-user-1.0.0.jar &
java -jar companion-order/target/companion-order-1.0.0.jar &
java -jar companion-payment/target/companion-payment-1.0.0.jar &
java -jar companion-gateway/target/companion-gateway-1.0.0.jar &
```

### 4. 测试API
```bash
curl -X POST http://localhost:8080/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "password": "123456",
    "nickname": "测试用户",
    "gender": 2,
    "role": 0
  }'
```

## 下一步开发

根据CLAUDE.md的要求，后续应该开发：

1. **订单服务** (companion-order)
   - Order实体
   - 订单CRUD操作
   - 订单状态管理
   - 服务地点关键词过滤

2. **支付服务** (companion-payment)
   - Payment实体
   - 支付流程处理
   - 退款机制
   - 第三方支付集成

3. **位置轨迹服务**
   - 实时位置监控
   - 电子围栏告警
   - 轨迹记录

4. **认证拦截器**
   - JWT验证中间件
   - 权限控制

5. **消息通知**
   - 订单状态变更通知
   - 支付结果通知

## 数据库表说明

### users 表
存储用户基本信息，主要字段：
- id: 用户ID
- username/password: 用户认证
- nickname/avatar: 用户展示
- gender/role: 业务分类（性别/购买者or提供者）
- real_name_status: 实名认证状态
- deposit_amount: 提供者押金
- balance: 账户余额
- status: 用户状态（活跃/非活跃/封禁）

### orders 表
存储订单信息：
- order_no: 订单编号
- buyer_id/provider_id: 参与者
- service_type/service_location: 服务详情
- price/status: 金额和状态

### payments 表
存储支付记录：
- order_id: 关联订单
- amount/status: 金额和支付状态
- transaction_id: 交易ID

## 配置文件位置

- 用户服务: `companion-user/src/main/resources/application.yml`
- 订单服务: `companion-order/src/main/resources/application.yml`
- 支付服务: `companion-payment/src/main/resources/application.yml`
- 网关: `companion-gateway/src/main/resources/application.yml`

所有配置包括：
- MySQL数据库连接
- Redis连接
- JWT密钥和过期时间
- 服务端口
- 日志级别

## 文件清单

项目生成了以下文件总数：

**Java代码文件**：12个
**配置文件**：5个（pom.xml + application.yml）
**文档**：4个（README.md、DEVELOPER_GUIDE.md、结构总结、数据库脚本）
**脚本**：2个（start-all.sh、start-all.bat）
**配置**：1个（.gitignore）

总计：24+文件，约2000+行代码和文档。

## 验收清单

- [x] 创建多模块Maven项目结构
- [x] 配置parent pom.xml及所有模块
- [x] 创建companion-common模块
  - [x] R.java统一返回类
  - [x] GlobalExceptionHandler异常处理
  - [x] BizException业务异常
  - [x] JwtUtil JWT工具
  - [x] Constants常量类
  - [x] User实体
- [x] 创建companion-user模块
  - [x] UserMapper接口
  - [x] UserService接口和实现
  - [x] UserController
  - [x] RegisterRequest/LoginRequest/UserResponse DTO
  - [x] 注册、登录、查询、更新、修改密码等功能
- [x] 创建companion-gateway网关
- [x] 创建companion-order和companion-payment模块框架
- [x] 数据库初始化脚本
- [x] 启动脚本
- [x] 完整的文档

## 注意事项

1. 修改数据库连接配置前，请确保MySQL已启动
2. 修改JWT密钥避免使用默认值
3. 所有微服务依赖Redis，请提前启动
4. 端口配置如有冲突，请在application.yml中修改
5. 首次启动建议查看日志，确认无错误
