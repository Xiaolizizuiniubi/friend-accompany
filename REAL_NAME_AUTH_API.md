# 实名认证功能 API 文档

## 概述

实名认证是陪玩平台重要的身份验证流程。用户需要按照以下步骤完成实名认证：

1. **上传身份证照片** - 上传正反面照片
2. **人脸识别** - 进行人脸识别验证
3. **提交认证信息** - 提交真实姓名、身份证号等信息
4. **等待审核** - 管理员审核认证信息
5. **认证完成** - 通过后状态更新为已认证

## API 端点

### 1. 上传身份证照片

**URL**: `POST /api/user/upload-id-card`

**认证**: 需要登录 (Bearer Token)

**请求参数**:
```
Content-Type: multipart/form-data

Parameters:
- frontImage (file, required) - 身份证正面照片
- backImage (file, required) - 身份证反面照片

文件限制:
- 单个文件最大5MB
- 支持格式: jpg, png, jpeg
```

**请求示例**:
```bash
curl -X POST http://localhost:8081/api/user/upload-id-card \
  -H "Authorization: Bearer your_token_here" \
  -F "frontImage=@front.jpg" \
  -F "backImage=@back.jpg"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "success": true,
    "message": "身份证照片上传成功",
    "frontImageUrl": "/static/uploads/id-card/2026/03/09/uuid.jpg",
    "backImageUrl": "/static/uploads/id-card/2026/03/09/uuid.jpg"
  }
}
```

**错误响应**:
```json
{
  "code": 400,
  "message": "文件大小不能超过5MB",
  "data": null
}
```

---

### 2. 人脸识别验证

**URL**: `POST /api/user/face-verify`

**认证**: 需要登录 (Bearer Token)

**请求参数**:
```
Content-Type: multipart/form-data

Parameters:
- faceImage (file, required) - 人脸照片

文件限制:
- 单个文件最大5MB
- 支持格式: jpg, png, jpeg
```

**请求示例**:
```bash
curl -X POST http://localhost:8081/api/user/face-verify \
  -H "Authorization: Bearer your_token_here" \
  -F "faceImage=@face.jpg"
```

**响应示例 (成功)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "verified": true,
    "message": "人脸识别成功"
  }
}
```

**响应示例 (失败)**:
```json
{
  "code": 400,
  "message": "人脸识别失败，请重试",
  "data": {
    "verified": false,
    "message": "人脸识别失败"
  }
}
```

**说明**:
- 当前为模拟实现，实际应集成第三方人脸识别API
- 可集成的服务: 阿里云人脸识别、腾讯云人脸识别、CloudWalk等
- 人脸照片需与身份证照片相同人物

---

### 3. 提交实名认证

**URL**: `POST /api/user/submit-real-name`

**认证**: 需要登录 (Bearer Token)

**请求参数**:
```
Content-Type: application/json

{
  "realName": "张三",                          # 真实姓名，必填
  "idCard": "110101199003071234",             # 身份证号（18位），必填
  "frontImageUrl": "/static/uploads/.../front.jpg",  # 正面照片URL，必填
  "backImageUrl": "/static/uploads/.../back.jpg"   # 反面照片URL，必填
}
```

**请求示例**:
```bash
curl -X POST http://localhost:8081/api/user/submit-real-name \
  -H "Authorization: Bearer your_token_here" \
  -H "Content-Type: application/json" \
  -d '{
    "realName": "张三",
    "idCard": "110101199003071234",
    "frontImageUrl": "/static/uploads/id-card/2026/03/09/front.jpg",
    "backImageUrl": "/static/uploads/id-card/2026/03/09/back.jpg"
  }'
```

**响应示例 (成功)**:
```json
{
  "code": 200,
  "message": "实名认证已提交，请等待审核",
  "data": {
    "id": 1,
    "userId": 101,
    "realName": "张三",
    "idCard": "1101****1234",              # 已脱敏，仅显示前4后4
    "authStatus": 0,
    "authStatusDesc": "待审核",
    "createTime": "2026-03-09T12:34:56"
  }
}
```

**错误响应**:
```json
{
  "code": 400,
  "message": "身份证号格式不正确，应为18位数字",
  "data": null
}
```

或者:
```json
{
  "code": 400,
  "message": "您已提交过实名认证，无需重复提交",
  "data": null
}
```

**业务规则**:
- 身份证号必须是18位数字
- 一个用户只能有一条待审核记录
- 驳回后可以重新提交
- 提交后 user.real_name_status 保持不变（0），待审核通过后才更新为1
- 身份证号存储时脱敏（仅保留前4后4）

---

### 4. 获取实名认证记录

**URL**: `GET /api/user/real-name-auth`

**认证**: 需要登录 (Bearer Token)

**请求参数**: 无

**请求示例**:
```bash
curl -X GET http://localhost:8081/api/user/real-name-auth \
  -H "Authorization: Bearer your_token_here"
```

**响应示例 (待审核)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "userId": 101,
    "realName": "张三",
    "idCard": "1101****1234",              # 已脱敏
    "frontImageUrl": "/static/uploads/id-card/2026/03/09/front.jpg",
    "backImageUrl": "/static/uploads/id-card/2026/03/09/back.jpg",
    "faceImageUrl": "/static/uploads/face-verify/2026/03/09/face.jpg",
    "authStatus": 0,
    "authStatusDesc": "待审核",
    "createTime": "2026-03-09T10:00:00"
  }
}
```

**响应示例 (已通过)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "userId": 101,
    "realName": "张三",
    "idCard": "1101****1234",
    "authStatus": 1,
    "authStatusDesc": "已认证",
    "authTime": "2026-03-09T15:30:00",
    "createTime": "2026-03-09T10:00:00"
  }
}
```

**响应示例 (已驳回)**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "userId": 101,
    "realName": "张三",
    "idCard": "1101****1234",
    "authStatus": 2,
    "authStatusDesc": "已驳回",
    "rejectReason": "身份证照片不清晰，请重新上传",
    "createTime": "2026-03-09T10:00:00"
  }
}
```

---

### 5. 管理员审核实名认证 (后期实现)

**URL**: `PUT /api/user/audit-real-name/{id}`

**认证**: 需要登录 + 管理员权限

**请求参数**:
```
Path Parameter:
- id (required) - 实名认证记录ID

Query Parameters:
- status (required) - 审核结果 (1=通过, 2=驳回)
- remark (optional) - 驳回原因（驳回时必填）
```

**请求示例 (通过)**:
```bash
curl -X PUT "http://localhost:8081/api/user/audit-real-name/1?status=1" \
  -H "Authorization: Bearer admin_token_here"
```

**请求示例 (驳回)**:
```bash
curl -X PUT "http://localhost:8081/api/user/audit-real-name/1?status=2&remark=身份证照片不清晰" \
  -H "Authorization: Bearer admin_token_here"
```

**响应示例 (成功)**:
```json
{
  "code": 200,
  "message": "实名认证已通过",
  "data": null
}
```

**错误响应**:
```json
{
  "code": 400,
  "message": "该认证记录已审核，不能再次审核",
  "data": null
}
```

**业务逻辑**:
- 审核通过后，user.real_name_status 更新为 1（已认证）
- 驳回后，用户可重新提交认证
- 需要管理员权限验证

---

## 完整流程示例

### 用户侧流程

```
1. 用户注册/登录，获得 token

   POST /api/user/login
   Response: { token: "eyJhbGciOiJIUzUxMiJ9..." }

2. 上传身份证照片

   POST /api/user/upload-id-card
   - frontImage: front.jpg
   - backImage: back.jpg
   Response: {
     frontImageUrl: "/static/uploads/id-card/...",
     backImageUrl: "/static/uploads/id-card/..."
   }

3. 进行人脸识别验证

   POST /api/user/face-verify
   - faceImage: face.jpg
   Response: { verified: true }

4. 提交实名认证信息

   POST /api/user/submit-real-name
   {
     "realName": "张三",
     "idCard": "110101199003071234",
     "frontImageUrl": "/static/uploads/id-card/.../front.jpg",
     "backImageUrl": "/static/uploads/id-card/.../back.jpg"
   }
   Response: {
     authStatus: 0 (待审核)
   }

5. 查询认证状态

   GET /api/user/real-name-auth
   Response: { authStatus: 0 或 1 或 2 }
```

### 管理员审核流程

```
1. 管理员登录获得 token

2. 查询待审核的认证记录

3. 审核通过或驳回

   PUT /api/user/audit-real-name/1?status=1
   或
   PUT /api/user/audit-real-name/1?status=2&remark=原因
```

---

## 数据安全和隐私说明

### 身份证号脱敏规则

- **存储方式**: 仅存储前4位和后4位，中间部分替换为****
- **示例**: `110101199003071234` → `1101****1234`
- **返回规则**: API响应中的身份证号始终脱敏

### 照片存储

- **存储位置**: 本地文件系统 (`uploads/` 目录)
- **URL格式**: `/static/uploads/{type}/{date}/{filename}`
- **后续升级**: 可升级到OSS（阿里云、腾讯云等）
- **安全建议**:
  - 配置访问权限控制
  - 添加过期删除策略
  - 配置HTTPS传输

### 访问控制

- **身份验证**: 所有实名认证接口需要 Bearer Token
- **ThreadLocal存储**: 用户信息通过 InterceptionFilter 设置到 ThreadLocal
- **数据脱敏**: 返回给客户端的身份证号始终脱敏

---

## 集成第三方服务

### 人脸识别

当前为模拟实现，可集成：
- **阿里云人脸识别**: https://help.aliyun.com/product/62866.html
- **腾讯云人脸识别**: https://cloud.tencent.com/product/facerecognition
- **旷视Face++**: https://www.faceplusplus.com.cn/

### 实现示例

```java
// 替换 RealNameAuthServiceImpl 中的 simulateFaceVerification 方法

private boolean simulateFaceVerification(String faceImageUrl) {
    // 调用第三方API
    FaceRecognitionClient client = new FaceRecognitionClient(apiKey, apiSecret);

    FaceVerificationResult result = client.verifyFace(
        faceImageUrl,
        idCardImageUrl
    );

    return result.isMatched() && result.getConfidence() > 0.9;
}
```

---

## 错误码说明

| 错误码 | 说明 | 处理建议 |
|------|------|--------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式 |
| 401 | 未授权/未登录 | 重新登录获取 token |
| 403 | 禁止访问 | 检查权限 |
| 500 | 服务器错误 | 联系技术支持 |

---

## ThreadLocal 用户上下文

### 设置用户信息

在 `AuthenticationInterceptor` 中自动设置：

```java
// JWT token 解析后，设置当前用户信息
UserContext.UserInfo userInfo = new UserContext.UserInfo(
    userId,
    username,
    phone,
    role,
    gender
);
UserContext.setUser(userInfo);
```

### 使用用户信息

在任何业务代码中获取当前用户：

```java
// 获取当前用户ID
Long userId = UserContext.getUserId();

// 获取当前用户信息
UserContext.UserInfo userInfo = UserContext.getUser();
String username = userInfo.getUsername();
Integer role = userInfo.getRole();
```

### 清理

在请求完成后自动清理（在 `AuthenticationInterceptor.afterCompletion()` 中）：

```java
UserContext.clear();
```

---

## 常见问题 (FAQ)

**Q: 身份证号在数据库中如何存储？**
A: 身份证号在数据库中只存储前4位和后4位，中间部分替换为****(如1101****1234)。这是安全考虑。

**Q: 照片上传后，如何升级到云存储？**
A: 修改 `FileUploadUtil` 类，将文件上传逻辑替换为调用OSS API即可。接口签名不变。

**Q: 人脸识别如何工作？**
A: 当前为模拟实现，接口返回成功。实际应集成第三方人脸识别服务，比对人脸照片与身份证照片是否匹配。

**Q: 用户多次提交实名认证会发生什么？**
A: 如果已有待审核或已通过的记录，系统会拒绝重新提交。驳回后可重新提交。

**Q: ThreadLocal 会造成内存泄漏吗？**
A: 不会。拦截器的 `afterCompletion()` 方法会自动清除 ThreadLocal，防止内存泄漏。

**Q: 如何在业务代码中获取当前用户ID？**
A: 使用 `UserContext.getUserId()` 即可，无需传递参数。

---

## 相关文档

- [项目结构说明](PROJECT_STRUCTURE.md)
- [开发者指南](DEVELOPER_GUIDE.md)
- [README](README.md)

