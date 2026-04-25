# UserController API 文档

## 概述

UserController 提供了用户相关的所有RESTful API接口，包括用户注册、登录、个人信息管理等功能。

## 接口列表

### 1. 用户注册

**接口**: `POST /api/users/register`

**权限**: 无需认证

**请求体**:
```json
{
  "username": "string (必填, 3-50字符)",
  "password": "string (必填, 6-20字符)",
  "realName": "string (必填, 最大50字符)",
  "userNumber": "string (必填, 最大50字符)",
  "email": "string (可选, 邮箱格式)",
  "phone": "string (可选, 手机号格式)",
  "roleCode": "string (必填, 角色编码: STUDENT/TEACHER/ADMIN)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "realName": "测试用户",
    "userNumber": "STU001",
    "email": "test@example.com",
    "phone": "13800138000",
    "roleName": "学生",
    "roleCode": "STUDENT",
    "status": 1
  }
}
```

**错误响应**:
- `USERNAME_EXISTS`: 用户名已存在
- `USER_NUMBER_EXISTS`: 学号/工号已存在
- `EMAIL_EXISTS`: 邮箱已存在
- `PHONE_EXISTS`: 手机号已存在
- `ROLE_NOT_FOUND`: 角色不存在

---

### 2. 用户登录

**接口**: `POST /api/users/login`

**权限**: 无需认证

**请求体**:
```json
{
  "username": "string (必填)",
  "password": "string (必填)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "testuser",
      "realName": "测试用户",
      "userNumber": "STU001",
      "email": "test@example.com",
      "phone": "13800138000",
      "roleName": "学生",
      "roleCode": "STUDENT",
      "status": 1
    }
  }
}
```

**错误响应**:
- `LOGIN_FAILED`: 用户名或密码错误
- `USER_DISABLED`: 用户已被禁用

---

### 3. 获取当前用户信息

**接口**: `GET /api/users/profile`

**权限**: 需要JWT认证

**请求头**:
```
Authorization: Bearer {token}
```

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "realName": "测试用户",
    "userNumber": "STU001",
    "email": "test@example.com",
    "phone": "13800138000",
    "roleName": "学生",
    "roleCode": "STUDENT",
    "status": 1
  }
}
```

---

### 4. 修改个人信息

**接口**: `PUT /api/users/profile`

**权限**: 需要JWT认证

**请求头**:
```
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "email": "string (可选, 邮箱格式)",
  "phone": "string (可选, 手机号格式)",
  "oldPassword": "string (必填, 用于验证身份)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "修改成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "realName": "测试用户",
    "userNumber": "STU001",
    "email": "newemail@example.com",
    "phone": "13900139000",
    "roleName": "学生",
    "roleCode": "STUDENT",
    "status": 1
  }
}
```

**错误响应**:
- `PASSWORD_ERROR`: 原密码错误
- `EMAIL_EXISTS`: 邮箱已被使用
- `PHONE_EXISTS`: 手机号已被使用

---

### 5. 修改密码

**接口**: `PUT /api/users/password`

**权限**: 需要JWT认证

**请求头**:
```
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "oldPassword": "string (必填)",
  "newPassword": "string (必填, 6-20字符)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "密码修改成功",
  "data": "密码修改成功"
}
```

**错误响应**:
- `PASSWORD_ERROR`: 原密码错误

---

### 6. 根据ID查询用户

**接口**: `GET /api/users/{id}`

**权限**: 需要ADMIN角色

**请求头**:
```
Authorization: Bearer {token}
```

**路径参数**:
- `id`: 用户ID

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "realName": "测试用户",
    "userNumber": "STU001",
    "email": "test@example.com",
    "phone": "13800138000",
    "roleName": "学生",
    "roleCode": "STUDENT",
    "status": 1
  }
}
```

---

### 7. 分页查询用户列表

**接口**: `GET /api/users`

**权限**: 需要ADMIN角色

**请求头**:
```
Authorization: Bearer {token}
```

**查询参数**:
- `page`: 页码（默认0）
- `size`: 每页大小（默认10）
- `username`: 用户名（模糊查询，可选）
- `role`: 角色编码（可选）
- `status`: 状态（0-禁用，1-启用，可选）

**示例**: `GET /api/users?page=0&size=10&username=test&role=STUDENT&status=1`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "username": "testuser",
        "realName": "测试用户",
        "userNumber": "STU001",
        "email": "test@example.com",
        "phone": "13800138000",
        "roleName": "学生",
        "roleCode": "STUDENT",
        "status": 1
      }
    ],
    "totalElements": 100,
    "totalPages": 10,
    "size": 10,
    "number": 0,
    "first": true,
    "last": false
  }
}
```

---

### 8. 修改用户状态

**接口**: `PUT /api/users/{id}/status`

**权限**: 需要ADMIN角色

**请求头**:
```
Authorization: Bearer {token}
```

**路径参数**:
- `id`: 用户ID

**请求体**:
```json
0  // 禁用
1  // 启用
```

**响应**:
```json
{
  "success": true,
  "message": "状态修改成功",
  "data": "状态修改成功"
}
```

---

### 9. 删除用户（软删除）

**接口**: `DELETE /api/users/{id}`

**权限**: 需要ADMIN角色

**请求头**:
```
Authorization: Bearer {token}
```

**路径参数**:
- `id`: 用户ID

**响应**:
```json
{
  "success": true,
  "message": "删除成功",
  "data": "删除成功"
}
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| `USERNAME_EXISTS` | 用户名已存在 |
| `USER_NUMBER_EXISTS` | 学号/工号已存在 |
| `EMAIL_EXISTS` | 邮箱已存在 |
| `PHONE_EXISTS` | 手机号已存在 |
| `ROLE_NOT_FOUND` | 角色不存在 |
| `LOGIN_FAILED` | 登录失败（用户名或密码错误） |
| `USER_DISABLED` | 用户已被禁用 |
| `USER_NOT_FOUND` | 用户不存在 |
| `PASSWORD_ERROR` | 密码错误 |

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带JWT Token
2. 密码使用BCrypt加密存储
3. 删除操作为软删除，不会真正删除数据
4. 所有接口都进行了参数校验，使用`@Valid`注解
5. 管理员权限的接口需要用户角色为`ADMIN`

