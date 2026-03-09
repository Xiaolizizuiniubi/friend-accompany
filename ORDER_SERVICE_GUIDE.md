# 订单服务快速启动指南

## 项目结构

订单服务（companion-order）是陪玩平台的核心微服务，负责处理：
- 订单的创建、查询和管理
- 服务期间的轨迹追踪（电子围栏）
- 用户的评价和投诉管理

## 预先准备

### 1. 数据库初始化

执行数据库脚本：

```bash
# 使用 MySQL 8.0+，字符集 utf8mb4
mysql -u root -p < db/init.sql
mysql -u root -p < db/update_order_tables.sql
```

### 2. 启动依赖服务

订单服务需要以下服务先启动：

```bash
# 1. 用户服务（必需）
cd companion-user
mvn spring-boot:run          # 运行在 8081 端口

# 2. API 网关（可选，但建议用于请求路由）
cd companion-gateway
mvn spring-boot:run          # 运行在 8080 端口

# 3. Redis（可选，用于缓存）
redis-server                 # 运行在 localhost:6379
```

### 3. 启动订单服务

```bash
cd companion-order
mvn spring-boot:run          # 运行在 8082 端口
```

## API 使用示例

### 创建订单
> 注：创建订单时会自动验证购买者和提供者身份（通过 Feign 调用用户服务）

```bash
curl -X POST http://localhost:8082/api/order \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "orderNo": "",
    "buyerId": 1,
    "providerId": 2,
    "serviceType": 1,
    "serviceDate": "2026-03-10",
    "startTime": "14:00",
    "endTime": "16:00",
    "locationPoi": "{\"name\": \"咖啡馆\", \"address\": \"xxx街xxx号\"}",
    "amount": 200.00,
    "depositAmount": 500.00,
    "platformFee": 20.00,
    "status": 0
  }'
```

### 查询用户订单
```bash
curl -X GET http://localhost:8082/api/order/user/1 \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### 更新订单状态
```bash
curl -X PUT "http://localhost:8082/api/order/1/status?status=1" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### 添加轨迹记录（电子围栏）
```bash
curl -X POST http://localhost:8082/api/order-track \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "orderId": 1,
    "latitude": 39.9042,
    "longitude": 116.4074,
    "locationDesc": "用户当前位置",
    "isInFence": 1,
    "recordType": 2
  }'
```

### 提交评价
```bash
curl -X POST http://localhost:8082/api/review \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "orderId": 1,
    "fromUserId": 1,
    "toUserId": 2,
    "score": 5,
    "content": "服务很好，态度友善",
    "tags": ["热情", "专业", "守时"]
  }'
```

### 创建投诉
```bash
curl -X POST http://localhost:8082/api/complaint \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "orderId": 1,
    "fromUserId": 1,
    "toUserId": 2,
    "reason": ["服务态度差", "未按时到达"],
    "images": ["https://example.com/image1.png"]
  }'
```

## Feign 客户端配置

订单服务通过 Feign 客户端调用用户服务：

```java
@FeignClient(name = "companion-user", url = "http://localhost:8081")
public interface UserServiceClient {
    @GetMapping("/api/user/{id}/check-buyer")
    R checkIsBuyer(@PathVariable("id") Long userId);
}
```

### URL 配置说明

- **本地开发**: `url = "http://localhost:8081"`
- **Docker 环境**: `url = "http://companion-user:8081"`
- **Kubernetes**: 使用服务发现（Eureka/Nacos）

## 订单状态流转

```
0: 待接单
  ↓
1: 待服务
  ↓
2: 服务中
  ↓
3: 待评价
  ↓
4: 已完成（或 5: 已取消 / 6: 投诉中）
```

## 评价审核状态

```
0: 待审核 → 1: 通过 / 2: 驳回
```

## 投诉处理状态

```
0: 待处理 → 1: 已处理（result: 1=支持投诉 2=支持被投诉 3=调解）
```

## 常见问题

### Q: Feign 调用用户服务失败
A: 检查用户服务是否在 8081 端口运行，或更新 application.yml 中的 URL

### Q: 订单号重复
A: 订单号使用 System.currentTimeMillis() + UUID 组合，重复的概率极低。如需更改，修改 OrderServiceImpl.generateOrderNo()

### Q: 如何测试电子围栏功能
A: 向 /api/order-track 接口连续添加轨迹记录，设置 isInFence 为 0 来模拟离开围栏

## 日志配置

修改 application.yml 调整日志级别：

```yaml
logging:
  level:
    com.companion: DEBUG  # 调试模式
    com.companion: INFO   # 生产模式
```

## 监控和调试

### 查看 SQL 语句
在 application.yml 启用 MyBatis 日志：
```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

### 查看 HTTP 请求
使用 Postman 或 curl 测试端点，或配置日志输出请求/响应信息

## 性能优化

1. **添加数据库索引**（已在 update_order_tables.sql 中完成）
2. **启用 Redis 缓存**（application.yml 已配置，需要运行 Redis）
3. **分页查询**（为大数据量查询添加分页参数）
4. **异步处理**（投诉处理、评价审核可考虑异步话）

## 安全性考虑

1. **身份验证**: 所有端点需要有效的 JWT token（除了获取协议等公开端点）
2. **权限校验**: 用户只能查看/修改自己的订单和评价（Controller 层需补充）
3. **数据脱敏**: 返回用户信息时需要脱敏（电话号、身份证等）
4. **速率限制**: 建议在网关层添加限流控制

## 下一步

1. ✅ 完成基础 CRUD 服务
2. ⏳ 添加权限校验（Controller 层补充检查）
3. ⏳ 实现订单支付流程（对接支付服务）
4. ⏳ 添加 Swagger API 文档
5. ⏳ 编写单元测试和集成测试
6. ⏳ 性能测试和优化
7. ⏳ 生产环境部署
