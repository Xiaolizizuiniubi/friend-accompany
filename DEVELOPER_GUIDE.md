# 开发者指南

## 项目结构详解

### companion-common 模块结构

```
companion-common/
├── src/main/java/com/companion/common/
│   ├── result/
│   │   └── R.java                    # 统一返回结果
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java   # 全局异常处理
│   │   └── BizException.java             # 业务异常
│   ├── jwt/
│   │   └── JwtUtil.java              # JWT工具
│   ├── constant/
│   │   └── Constants.java            # 常量
│   └── entity/
│       └── User.java                 # 用户实体
└── pom.xml
```

## 新增服务模块步骤

### 1. 创建新模块目录

```bash
mkdir companion-new-service
```

### 2. 创建 pom.xml

参考现有模块的 pom.xml，修改artifactId。

### 3. 创建启动应用

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.companion"})
public class CompanionNewServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CompanionNewServiceApplication.class, args);
    }
}
```

### 4. 配置 application.yml

```yaml
spring:
  application:
    name: companion-new-service
  datasource:
    url: jdbc:mysql://localhost:3306/companion_db?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=UTC
    username: root
    password: root

server:
  port: 8084  # 使用新的端口
```

### 5. 创建实体、Mapper、Service、Controller

参考 companion-user 的实现。

## MyBatis-Plus 使用指南

### 基础Mapper操作

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // BaseMapper 已提供基础CRUD方法:
    // save、saveBatch、updateById、updateBatchById
    // getById、getByIds、list、page、remove、removeById

    // 自定义方法
    User selectByUsername(String username);
}
```

### Service 继承 IService

```java
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    // 继承 ServiceImpl 自动注入 baseMapper
    // 已提供基础方法：save、update、remove、getById等

    @Override
    public User getUserInfo(Long userId) {
        return getById(userId);  // 继承的方法
    }
}
```

### Lambda 查询

```java
// 单个查询
User user = userService.getOne(
    new LambdaQueryWrapper<User>()
        .eq(User::getUsername, username)
);

// 列表查询
List<User> users = userService.list(
    new LambdaQueryWrapper<User>()
        .eq(User::getStatus, 1)
        .orderByDesc(User::getCreateTime)
);

// 分页查询
IPage<User> page = userService.page(
    new Page<>(pageNum, pageSize),
    new LambdaQueryWrapper<User>()
        .eq(User::getRole, role)
);
```

### 更新操作

```java
// 更新单个
userService.updateById(user);

// 更新多个
userService.updateBatchById(userList);

// 条件更新
userService.update(null, new LambdaUpdateWrapper<User>()
    .eq(User::getId, userId)
    .set(User::getStatus, 1));
```

## JWT 工具使用

### 生成token

```java
// 基础token
String token = jwtUtil.generateToken(userId, username);

// 包含自定义claims
Map<String, Object> claims = new HashMap<>();
claims.put("role", user.getRole());
claims.put("gender", user.getGender());
String token = jwtUtil.generateToken(userId, username, claims);
```

### 解析token

```java
// 验证token
if (jwtUtil.validateToken(token)) {
    // token有效
}

// 获取claims
Claims claims = jwtUtil.parseToken(token);

// 获取用户ID
Long userId = jwtUtil.getUserId(token);

// 获取username
String username = jwtUtil.getUsername(token);

// 获取自定义claim
Integer role = ((Number) jwtUtil.getClaim(token, "role")).intValue();
```

## 异常处理

### 使用业务异常

```java
// 带消息和错误码
throw new BizException(400, "参数错误");

// 只带消息（默认错误码400）
throw new BizException("用户不存在");

// 响应信息
R.fail(400, "参数错误");
R.error("系统错误");
R.unauthorized("未授权");
```

## 返回结果规范

```java
// 成功返回数据
return R.success(userData);

// 成功返回，自定义消息
return R.success(userData, "查询成功");

// 成功返回，无数据
return R.success();

// 失败返回
return R.fail(400, "参数错误");

// 错误返回
return R.error("系统错误");

// 未授权
return R.unauthorized("token无效");

// 禁止访问
return R.forbidden("权限不足");
```

## 添加新的业务实体

### 1. 创建实体类

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")
public class Order implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("buyer_id")
    private Long buyerId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
```

### 2. 创建Mapper

```java
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    List<Order> selectByBuyerId(Long buyerId);
}
```

### 3. 创建Service

```java
public interface OrderService extends IService<Order> {
    List<Order> getOrdersByBuyer(Long buyerId);
    Order createOrder(Order order);
}

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    // 实现方法
}
```

### 4. 创建Controller

```java
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/buyer/{buyerId}")
    public R<List<Order>> getByBuyer(@PathVariable Long buyerId) {
        List<Order> orders = orderService.getOrdersByBuyer(buyerId);
        return R.success(orders);
    }

    @PostMapping
    public R<Order> create(@RequestBody Order order) {
        Order saved = orderService.createOrder(order);
        return R.success(saved, "订单创建成功");
    }
}
```

## 数据库迁移

使用Flyway或Liquibase管理数据库版本：

### 使用Flyway

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

在 `src/main/resources/db/migration/` 下创建版本化脚本：

- V1__Create_users_table.sql
- V2__Create_orders_table.sql
- V3__Add_payment_table.sql

## 性能优化建议

### 1. 数据库优化

```sql
-- 添加索引
ALTER TABLE users ADD INDEX idx_username (username);
ALTER TABLE orders ADD INDEX idx_buyer_id (buyer_id);
ALTER TABLE orders ADD INDEX idx_status (status);

-- 字段定长优化
ALTER TABLE users MODIFY username VARCHAR(50) NOT NULL;
```

### 2. Redis缓存

```java
@Service
public class UserServiceImpl {
    @Autowired
    private RedisTemplate<String, User> redisTemplate;

    public User getUserInfo(Long userId) {
        String key = "user:" + userId;

        // 先查缓存
        User user = (User) redisTemplate.opsForValue().get(key);
        if (user != null) {
            return user;
        }

        // 查数据库
        user = baseMapper.selectById(userId);
        if (user != null) {
            // 缓存24小时
            redisTemplate.opsForValue().set(key, user, 24, TimeUnit.HOURS);
        }

        return user;
    }
}
```

### 3. 分页优化

```java
// 使用分页而不是一次加载全部
IPage<Order> page = orderService.page(
    new Page<>(pageNum, pageSize),
    new LambdaQueryWrapper<Order>()
        .eq(Order::getBuyerId, buyerId)
        .orderByDesc(Order::getCreateTime)
);
```

## 日志最佳实践

```java
@Slf4j
@Service
public class UserServiceImpl {

    public User login(String username, String password) {
        log.info("User login attempt: username={}", username);

        try {
            User user = getUserByUsername(username);
            if (user == null) {
                log.warn("Login failed: user not found, username={}", username);
                throw new BizException("用户不存在");
            }

            log.info("User login successful: userId={}, username={}", user.getId(), username);
            return user;
        } catch (Exception e) {
            log.error("Login error: username={}", username, e);
            throw e;
        }
    }
}
```

## 单元测试示例

```java
@SpringBootTest(classes = CompanionUserApplication.class)
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    public void testRegister() {
        User user = userService.register(
            "testuser",
            "password123",
            "测试用户",
            2,
            0
        );

        assertNotNull(user.getId());
        assertEquals("testuser", user.getUsername());
    }
}
```

## REST API 最佳实践

### 1. 路径设计

```
POST   /api/v1/users              - 创建用户
GET    /api/v1/users              - 列表用户
GET    /api/v1/users/{id}         - 获取单个用户
PUT    /api/v1/users/{id}         - 更新用户
DELETE /api/v1/users/{id}         - 删除用户
POST   /api/v1/users/{id}/login   - 用户登录
POST   /api/v1/users/batch        - 批量操作
```

### 2. 错误响应统一格式

```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

### 3. 分页响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [...],
    "total": 100,
    "pages": 10,
    "current": 1,
    "size": 10
  }
}
```

## 常用注解

### MyBatis-Plus 注解

| 注解 | 说明 |
|------|------|
| @TableName | 表名 |
| @TableId | 主键 |
| @TableField | 字段映射 |
| @TableLogic | 逻辑删除 |
| @Version | 版本控制 |

### Spring 注解

| 注解 | 说明 |
|------|------|
| @Service | 服务类 |
| @Repository | 仓储类 |
| @Controller | 控制器 |
| @RestController | REST控制器 |
| @Autowired | 自动装配 |
| @Transactional | 事务 |

### Validation 注解

| 注解 | 说明 |
|------|------|
| @NotNull | 不为null |
| @NotBlank | 不为空字符串 |
| @NotEmpty | 不为空集合 |
| @Min | 最小值 |
| @Max | 最大值 |

## 部署建议

### Docker 部署

创建 Dockerfile：

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/companion-user-1.0.0.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
```

构建镜像：

```bash
docker build -t companion-user:1.0.0 .
```

运行容器：

```bash
docker run -d -p 8081:8081 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/companion_db" \
  -e SPRING_DATASOURCE_USERNAME="root" \
  -e SPRING_DATASOURCE_PASSWORD="root" \
  companion-user:1.0.0
```

### Kubernetes 部署

创建 deployment.yaml：

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: companion-user
spec:
  replicas: 3
  selector:
    matchLabels:
      app: companion-user
  template:
    metadata:
      labels:
        app: companion-user
    spec:
      containers:
      - name: companion-user
        image: companion-user:1.0.0
        ports:
        - containerPort: 8081
        env:
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:mysql://mysql:3306/companion_db"
        resources:
          limits:
            memory: "512Mi"
            cpu: "500m"
```

部署：

```bash
kubectl apply -f deployment.yaml
```
