# 协议签署功能 API 文档

## 概述

协议签署是陪玩平台重要的法律合规流程。用户需要在使用服务前签署相关协议：

- **购买者（女性用户）** 需要签署：
  1. 陪玩服务协议
  2. 隐私政策

- **服务提供者** 需要额外签署：
  1. 陪玩服务协议
  2. 押金托管规则
  3. 隐私政策

## API 端点

### 1. 获取协议内容

**URL**: `GET /api/user/agreement/{type}`

**认证**: 可选（未登录时不显示签署状态）

**路径参数**:
```
- type (required) - 协议类型 (1=陪玩协议, 2=押金规则, 3=隐私政策)
```

**请求示例**:
```bash
curl -X GET "http://localhost:8081/api/user/agreement/1" \
  -H "Authorization: Bearer your_token_here"
```

**响应示例 (成功)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "agreementType": 1,
    "agreementTypeName": "陪玩服务协议",
    "content": "<h1>陪玩服务协议</h1>...",
    "signed": false
  }
}
```

**协议类型说明**:
| 类型 | 值 | 描述 |
|------|----|----|
| 陪玩服务协议 | 1 | 服务规范和用户责任 |
| 押金托管规则 | 2 | 提供者押金相关规则 |
| 隐私政策 | 3 | 数据隐私和保护说明 |

---

### 2. 签署协议

**URL**: `POST /api/user/sign-agreement`

**认证**: 需要登录 (Bearer Token)

**请求参数**:
```
Content-Type: application/json

{
  "agreementType": 1    # 协议类型（必填）
}
```

**请求示例**:
```bash
curl -X POST http://localhost:8081/api/user/sign-agreement \
  -H "Authorization: Bearer your_token_here" \
  -H "Content-Type: application/json" \
  -d '{
    "agreementType": 1
  }'
```

**响应示例 (成功)**:
```json
{
  "code": 200,
  "message": "协议签署成功",
  "data": {
    "id": 1,
    "userId": 101,
    "agreementType": 1,
    "agreementTypeName": "陪玩服务协议",
    "signTime": "2026-03-09T12:34:56",
    "ipAddress": "192.168.1.100",
    "createTime": "2026-03-09T12:34:56",
    "success": true,
    "message": "协议签署成功"
  }
}
```

**响应示例 (失败)**:
```json
{
  "code": 400,
  "message": "无效的协议类型",
  "data": null
}
```

**业务规则**:
- 用户可多次签署同一协议（新建记录）
- IP地址自动从请求头获取
- User-Agent 自动记录（设备/浏览器信息）
- 签署时间自动记录为当前时间

---

### 3. 获取用户已签署的所有协议

**URL**: `GET /api/user/agreements`

**认证**: 需要登录 (Bearer Token)

**请求参数**: 无

**请求示例**:
```bash
curl -X GET http://localhost:8081/api/user/agreements \
  -H "Authorization: Bearer your_token_here"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 2,
    "agreements": [
      {
        "id": 1,
        "userId": 101,
        "agreementType": 1,
        "agreementTypeName": "陪玩服务协议",
        "signTime": "2026-03-09T10:00:00",
        "ipAddress": "192.168.1.100",
        "createTime": "2026-03-09T10:00:00"
      },
      {
        "id": 2,
        "userId": 101,
        "agreementType": 3,
        "agreementTypeName": "隐私政策",
        "signTime": "2026-03-09T10:05:00",
        "ipAddress": "192.168.1.100",
        "createTime": "2026-03-09T10:05:00"
      }
    ]
  }
}
```

---

### 4. 检查用户是否已签署协议

**URL**: `GET /api/user/agreement/check/{type}`

**认证**: 需要登录 (Bearer Token)

**路径参数**:
```
- type (required) - 协议类型 (1, 2, 或 3)
```

**请求示例**:
```bash
curl -X GET "http://localhost:8081/api/user/agreement/check/1" \
  -H "Authorization: Bearer your_token_here"
```

**响应示例 (已签署)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "agreementType": 1,
    "agreementTypeName": "陪玩服务协议",
    "signed": true
  }
}
```

**响应示例 (未签署)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "agreementType": 1,
    "agreementTypeName": "陪玩服务协议",
    "signed": false
  }
}
```

---

## 前端集成指南

### 完整的协议签署流程

```javascript
// 1. 用户登录
const loginResponse = await fetch('/api/user/login', {
  method: 'POST',
  body: JSON.stringify({
    username: 'user',
    password: 'password'
  })
});
const { data: { token } } = await loginResponse.json();

// 2. 获取协议内容并显示
const agreementResponse = await fetch('/api/user/agreement/1', {
  headers: { 'Authorization': `Bearer ${token}` }
});
const { data: { content } } = await agreementResponse.json();
document.getElementById('agreement-content').innerHTML = content;

// 3. 用户阅读并点击"同意"按钮
document.getElementById('agree-btn').addEventListener('click', async () => {
  // 4. 签署协议
  const signResponse = await fetch('/api/user/sign-agreement', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      agreementType: 1
    })
  });

  if (signResponse.ok) {
    console.log('协议签署成功');
    // 显示下一个协议或完成引导
  }
});
```

### 注册后的协议签署流程

```javascript
// 注册完成后，前端应该引导用户签署协议
async function guideUserToSignAgreements(token, userRole) {
  // 购买者需要签署的协议
  const agreementsToSign = [
    { type: 1, name: '陪玩服务协议' },
    { type: 3, name: '隐私政策' }
  ];

  // 提供者额外需要签署
  if (userRole === 'provider') {
    agreementsToSign.push({ type: 2, name: '押金托管规则' });
  }

  // 逐个显示并签署协议
  for (const agreement of agreementsToSign) {
    // 检查是否已签署
    const checkResponse = await fetch(`/api/user/agreement/check/${agreement.type}`, {
      headers: { 'Authorization': `Bearer ${token}` }
    });
    const { data: { signed } } = await checkResponse.json();

    if (!signed) {
      // 显示协议内容供用户阅读
      const contentResponse = await fetch(`/api/user/agreement/${agreement.type}`, {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      const { data: { content } } = await contentResponse.json();

      // 显示模态框
      showAgreementModal(agreement.name, content);

      // 等待用户同意
      await waitForUserAgreement();

      // 提交签署
      await fetch('/api/user/sign-agreement', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ agreementType: agreement.type })
      });
    }
  }
}
```

---

## IP 地址获取

服务器从以下来源依次获取客户端 IP：

1. **X-Forwarded-For** 请求头（代理或负载均衡环境）
   - 格式：`ip1, ip2, ip3`
   - 使用第一个 IP

2. **X-Real-IP** 请求头（代理环境）

3. **getRemoteAddr()** 直接获取（直连）

### 代理配置示例

**Nginx 配置**:
```nginx
location /api/ {
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_pass http://backend;
}
```

**LoadBalancer 配置**:
```yaml
# Spring Cloud config
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/user/**
          filters:
            - AddRequestHeader=X-Forwarded-For, {remote_addr}
```

---

## 数据安全

### 记录的信息

每次协议签署都会记录：
- `user_id` - 用户ID
- `agreement_type` - 协议类型
- `sign_time` - 签署时间
- `ip_address` - 签署时的IP地址
- `user_agent` - 用户设备信息（浏览器、操作系统等）
- `create_time` - 记录创建时间

### 隐私保护

- IP 地址用于审计，不用于定位或追踪
- User-Agent 仅用于设备识别
- 签署记录保存于数据库，受访问控制保护
- GDPR 合规：用户可申请删除签署记录（受法律限制）

---

## 错误码说明

| 错误码 | 说明 | 处理建议 |
|------|------|--------|
| 200 | 成功 | - |
| 400 | 无效的协议类型 | 检查 agreementType 参数 |
| 401 | 未授权/未登录 | 重新登录获取 token |
| 500 | 服务器错误 | 联系技术支持 |

---

## 协议内容管理

### 修改协议内容

协议内容在 `AgreementSignServiceImpl` 中硬编码。如需修改：

1. 编辑 `AgreementSignServiceImpl` 中的相应常量：
   - `SERVICE_AGREEMENT_CONTENT`
   - `DEPOSIT_RULES_CONTENT`
   - `PRIVACY_POLICY_CONTENT`

2. 重新编译和部署

### 后期版本建议

- 将协议内容存储到数据库
- 支持协议版本管理
- 支持多语言协议
- 支持管理后台编辑协议

---

## 日志示例

```
INFO c.c.u.c.AgreementSignController - Get agreement content: type=1
INFO c.c.u.s.i.AgreementSignServiceImpl - Agreement signed: userId=101, type=1, ip=192.168.1.100
```

---

## 常见问题 (FAQ)

**Q: 用户意外签署了错误的协议怎么办？**
A: 时间可以重新签署。系统允许多次签署同一协议，最后一次签署时间为准。

**Q: IP地址在代理环境中不准确怎么办？**
A: 配置代理服务器（如Nginx）传递 `X-Forwarded-For` 或 `X-Real-IP` 请求头。

**Q: 如何验证用户是否完成了全部必修协议？**
A: 调用 `GET /api/user/agreements` 检查签署列表或逐个调用 `GET /api/user/agreement/check/{type}`。

**Q: 协议可以在线更新吗？**
A: 当前为硬编码实现。建议后期扩展为数据库存储，支持版本管理。

---

## 相关文档

- [README.md](README.md) - 项目说明
- [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) - 开发指南
- [REAL_NAME_AUTH_API.md](REAL_NAME_AUTH_API.md) - 实名认证API文档
