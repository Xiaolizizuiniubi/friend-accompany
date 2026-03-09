# 陪玩平台 - friend-accompany

一个基于Spring Boot 3.2和Spring Cloud的多模块女性用户陪玩服务平台。

## 项目概述

连接女性用户（购买者）与男性/女性陪玩（提供者）的线下陪伴服务平台，提供订单、支付、用户等核心服务。

## 项目架构

```
friend-accompany/
├── companion-common/      # 公共模块（工具、常量、实体）
├── companion-user/        # 用户服务（8081）
├── companion-order/       # 订单服务（8082）
├── companion-payment/     # 支付服务（8083）
├── companion-gateway/     # API网关（8080）
└── sql/                   # 数据库脚本
```

## 技术栈

- **后端框架**：Spring Boot 3.2.0, Spring Cloud 2023.0.0
- **数据库**：MySQL 8.0（字符集utf8mb4）
- **ORM框架**：MyBatis-Plus 3.5.4
- **缓存**：Redis
- **认证**：JWT (io.jsonwebtoken)
- **密码加密**：BCrypt
- **Java版本**：Java 17

## 模块说明

### companion-common（公共模块）

**主要类**：

1. **R.java** - 统一返回结果类
   - `R.success()` - 成功返回
   - `R.fail()` - 失败返回
   - `R.error()` - 错误返回
   - `R.unauthorized()` - 未授权返回
   - `R.forbidden()` - 禁止访问返回

2. **GlobalExceptionHandler.java** - 全局异常处理器
   - 处理业务异常（BizException）
   - 处理参数校验异常
   - 处理运行时异常
   - 处理通用异常

3. **BizException.java** - 业务异常类
   - 带自定义错误码和消息

4. **JwtUtil.java** - JWT工具类
   - `generateToken()` - 生成token
   - `parseToken()` - 解析token
   - `validateToken()` - 验证token
   - `getUserId()` - 获取用户ID
   - `getUsername()` - 获取用户名

5. **Constants.java** - 常量类
   - Gender（性别）：MALE(1), FEMALE(2)
   - Role（角色）：BUYER(0购买者), PROVIDER(1提供者)
   - OrderStatus（订单状态）：PENDING, ACCEPTED, IN_PROGRESS等
   - PaymentStatus（支付状态）：PENDING, SUCCESS, FAILED等
   - UserStatus（用户状态）：ACTIVE, INACTIVE, BANNED

6. **User.java** - 用户实体
   - 包含所有用户相关字段
   - 配置逻辑删除、时间自填充等

### companion-user（用户服务，8081）

**主要功能**：

- 用户注册（校验购买者必须是女性）
- 用户登录（返回JWT token）
- 用户信息查询
- 用户信息更新
- 密码修改
- 用户名/手机号查询

**关键Controller**：

```
POST   /api/v1/users/register    - 用户注册
POST   /api/v1/users/login       - 用户登录
GET    /api/v1/users/{userId}    - 获取用户信息
GET    /api/v1/users/profile     - 获取当前登录用户信息
PUT    /api/v1/users/{userId}    - 更新用户信息
POST   /api/v1/users/{userId}/change-password - 修改密码
GET    /api/v1/users/search/username/{username} - 按用户名查询
```

**Service层方法**：

- `register()` - 注册用户
- `login()` - 登录用户
- `getUserInfo()` - 获取用户信息
- `updateUserInfo()` - 更新用户信息
- `changePassword()` - 修改密码
- `getUserByUsername()` - 根据用户名查询
- `getUserByPhone()` - 根据手机号查询

### companion-gateway（API网关，8080）

**功能**：

- 统一入口路由（端口8080）
- 路由到各个微服务
- 限流控制
- 负载均衡（可选）

**路由配置**：

```
/api/v1/users/**     -> http://localhost:8081
/api/v1/orders/**    -> http://localhost:8082
/api/v1/payments/**  -> http://localhost:8083
```

## 快速开始

### 1. 前置条件

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Redis

### 2. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

或在MySQL客户端执行 `sql/init.sql` 文件。

### 3. 配置数据库连接

修改各模块的 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/companion_db?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=UTC
    username: root      # 修改为实际用户名
    password: root      # 修改为实际密码
```

### 4. 配置Redis连接

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password:           # 如有密码请填写
```

### 5. 编译项目

```bash
mvn clean package
```

### 6. 启动服务

```bash
# 启动用户服务（8081）
java -jar companion-user/target/companion-user-1.0.0.jar

# 启动订单服务（8082）
java -jar companion-order/target/companion-order-1.0.0.jar

# 启动支付服务（8083）
java -jar companion-payment/target/companion-payment-1.0.0.jar

# 启动API网关（8080）
java -jar companion-gateway/target/companion-gateway-1.0.0.jar
```

或在IDE中直接运行启动类：
- `CompanionUserApplication`
- `CompanionOrderApplication`
- `CompanionPaymentApplication`
- `CompanionGatewayApplication`

## API 示例

### 1. 用户注册

```bash
curl -X POST http://localhost:8080/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "lisisi",
    "password": "123456",
    "nickname": "丽丽",
    "gender": 2,
    "role": 0
  }'
```

**响应**：

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "lisisi",
    "nickname": "丽丽",
    "gender": 2,
    "role": 0,
    "realNameStatus": 0,
    "status": 1,
    "depositAmount": 0,
    "balance": 0,
    "createTime": "2026-03-09T12:00:00"
  }
}
```

### 2. 用户登录

```bash
curl -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "lisisi",
    "password": "123456"
  }'
```

**响应**：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "user": {
      "id": 1,
      "username": "lisisi",
      "nickname": "丽丽",
      "gender": 2,
      "role": 0,
      "realNameStatus": 0,
      "status": 1
    },
    "token": "eyJhbGciOiJIUzUxMiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoibGlzaXNpIiwiaWF0IjoxNzE0NzU2ODAwLCJleHAiOjE3MTQ4NDMyMDB9.xxx"
  }
}
```

### 3. 获取用户信息

```bash
curl -X GET http://localhost:8080/api/v1/users/1 \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxx"
```

### 4. 更新用户信息

```bash
curl -X PUT http://localhost:8080/api/v1/users/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxx" \
  -d '{
    "nickname": "新昵称",
    "bio": "个人简介"
  }'
```

### 5. 修改密码

```bash
curl -X POST http://localhost:8080/api/v1/users/1/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxx" \
  -d '{
    "oldPassword": "123456",
    "newPassword": "newPassword123"
  }'
```

## 核心业务规则

1. **购买者性别限制**：购买者（role=0）必须是女性（gender=2）
2. **服务地点限制**：需要在Controller中添加关键词过滤，禁止酒店、私人住宅等高风险场所
3. **押金机制**：提供者接单前需要缴纳押金（≥500元）
4. **电子围栏**：在订单进行中时，需要实时监控双方位置

## 配置说明

### JWT配置

修改 `application.yml`：

```yaml
jwt:
  secret: your-secret-key-here            # JWT密钥（建议使用32位以上）
  expiration: 86400000                     # token过期时间（毫秒），默认24小时
```

### 数据库字符集

确保使用 `utf8mb4` 字符集以支持所有Unicode字符（包括emoji）：

```sql
CREATE DATABASE companion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 扩展建议

### 1. 添加订单服务

在 `companion-order` 模块中实现：
- Order实体和Mapper
- OrderService（创建订单、接单、完成订单等）
- OrderController

### 2. 添加支付服务

在 `companion-payment` 模块中实现：
- Payment实体和Mapper
- PaymentService（创建支付、回调处理等）
- PaymentController
- 集成第三方支付（支付宝、微信等）

### 3. 认证拦截器

添加JWT认证拦截器，在网关层验证token，保护需要认证的API。

### 4. 日志追踪

集成ELK或其他日志系统，便于问题排查。

### 5. 监控告警

集成Prometheus和Grafana，监控服务健康情况。

## 文件结构

```
companion-user/
├── src/main/java/com/companion/user/
│   ├── CompanionUserApplication.java     # 启动类
│   ├── controller/
│   │   └── UserController.java           # 用户控制器
│   ├── service/
│   │   ├── UserService.java              # 用户服务接口
│   │   └── impl/
│   │       └── UserServiceImpl.java       # 用户服务实现
│   ├── mapper/
│   │   └── UserMapper.java               # 用户Mapper
│   └── dto/
│       ├── RegisterRequest.java          # 注册请求
│       ├── LoginRequest.java             # 登录请求
│       └── UserResponse.java             # 用户响应
└── src/main/resources/
    └── application.yml                   # 配置文件
```

## 常见问题

### Q: 启动时报"密码不正确"错误
**A**: 检查 `application.yml` 中的数据库用户名和密码配置。

### Q: 注册时提示"购买者只能是女性"
**A**: 这是正常的业务逻辑限制，创建购买者账户时必须设置 `gender=2`。

### Q: Token验证失败
**A**: 确保 `jwt.secret` 配置一致，且token未过期。

### Q: 密码验证错误
**A**: 密码采用BCrypt加密，注册时密码会被加密存储。

## 许可证

MIT

## 联系方式

如有问题或建议，请提交Issue或Pull Request。
