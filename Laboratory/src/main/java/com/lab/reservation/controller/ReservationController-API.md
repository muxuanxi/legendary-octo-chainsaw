# ReservationController API 文档

## 概述

ReservationController 提供了预约相关的所有RESTful API接口，包括预约创建、查询、修改、取消、审核等功能。

## 接口列表

### 1. 创建预约

**接口**: `POST /api/reservations`

**权限**: 需要JWT认证

**请求体**:
```json
{
  "labId": 1,
  "startTime": "2024-01-01T08:00:00",
  "endTime": "2024-01-01T10:00:00",
  "purpose": "课程实验",
  "equipmentIds": [1, 2]
}
```

**响应**:
```json
{
  "success": true,
  "message": "预约创建成功，等待审核",
  "data": {
    "id": 1,
    "userId": 1,
    "userName": "张三",
    "labId": 1,
    "labName": "计算机实验室A",
    "labNumber": "LAB001",
    "startTime": "2024-01-01T08:00:00",
    "endTime": "2024-01-01T10:00:00",
    "purpose": "课程实验",
    "status": 0,
    "createTime": "2024-01-01T07:00:00"
  }
}
```

**错误响应**:
- `LAB_NOT_FOUND`: 实验室不存在
- `LAB_CLOSED`: 实验室已关闭
- `INVALID_TIME`: 时间参数无效
- `TIME_CONFLICT`: 时间冲突
- `OUT_OF_HOURS`: 预约时间不在开放时间内

---

### 2. 查询我的预约

**接口**: `GET /api/reservations`

**权限**: 需要JWT认证

**查询参数**:
- `status`: 状态（0-待审核，1-已通过，2-已拒绝，3-已取消，可选）
- `startDate`: 开始日期（可选，ISO格式：2024-01-01）
- `endDate`: 结束日期（可选，ISO格式：2024-01-31）

**示例**: `GET /api/reservations?status=1&startDate=2024-01-01&endDate=2024-01-31`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "userName": "张三",
      "labId": 1,
      "labName": "计算机实验室A",
      "labNumber": "LAB001",
      "startTime": "2024-01-01T08:00:00",
      "endTime": "2024-01-01T10:00:00",
      "purpose": "课程实验",
      "status": 1,
      "approverName": "李老师",
      "approveTime": "2024-01-01T07:30:00",
      "createTime": "2024-01-01T07:00:00"
    }
  ]
}
```

---

### 3. 获取预约详情

**接口**: `GET /api/reservations/{id}`

**权限**: 需要JWT认证

**路径参数**:
- `id`: 预约ID

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "userId": 1,
    "userName": "张三",
    "labId": 1,
    "labName": "计算机实验室A",
    "labNumber": "LAB001",
    "startTime": "2024-01-01T08:00:00",
    "endTime": "2024-01-01T10:00:00",
    "purpose": "课程实验",
    "status": 1,
    "approverId": 2,
    "approverName": "李老师",
    "approveTime": "2024-01-01T07:30:00",
    "approveRemark": "同意",
    "createTime": "2024-01-01T07:00:00"
  }
}
```

---

### 4. 修改预约

**接口**: `PUT /api/reservations/{id}`

**权限**: 需要JWT认证（只能修改自己的预约）

**路径参数**:
- `id`: 预约ID

**请求体**:
```json
{
  "startTime": "2024-01-01T09:00:00",
  "endTime": "2024-01-01T11:00:00",
  "purpose": "修改后的用途"
}
```

**响应**:
```json
{
  "success": true,
  "message": "修改成功，需要重新审核",
  "data": { ... }
}
```

**错误响应**:
- `RESERVATION_STARTED`: 预约已开始，无法修改
- `PERMISSION_DENIED`: 无权修改此预约
- `TIME_CONFLICT`: 时间冲突

---

### 5. 取消预约

**接口**: `DELETE /api/reservations/{id}`

**权限**: 需要JWT认证（只能取消自己的预约）

**路径参数**:
- `id`: 预约ID

**响应**:
```json
{
  "success": true,
  "message": "取消成功",
  "data": "取消成功"
}
```

**错误响应**:
- `RESERVATION_STARTED`: 预约已开始，无法取消
- `PERMISSION_DENIED`: 无权取消此预约

---

### 6. 获取待审核预约列表

**接口**: `GET /api/reservations/pending`

**权限**: 需要TEACHER或ADMIN角色

**查询参数**:
- `page`: 页码（默认0）
- `size`: 每页大小（默认10）

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "userId": 1,
        "userName": "张三",
        "labId": 1,
        "labName": "计算机实验室A",
        "startTime": "2024-01-01T08:00:00",
        "endTime": "2024-01-01T10:00:00",
        "purpose": "课程实验",
        "status": 0
      }
    ],
    "totalElements": 10,
    "totalPages": 1,
    "size": 10,
    "number": 0
  }
}
```

---

### 7. 审核预约

**接口**: `PUT /api/reservations/{id}/approve`

**权限**: 需要TEACHER或ADMIN角色

**路径参数**:
- `id`: 预约ID

**请求体**:
```json
{
  "status": 1,
  "remark": "同意"
}
```

**状态说明**:
- `1`: 通过
- `2`: 拒绝

**响应**:
```json
{
  "success": true,
  "message": "审核成功",
  "data": { ... }
}
```

**错误响应**:
- `RESERVATION_ALREADY_PROCESSED`: 预约已处理
- `PERMISSION_DENIED`: 无权审核此预约
- `TIME_CONFLICT`: 时间冲突（审批通过时检查）

**权限说明**:
- 教师只能审核自己管理的实验室的预约
- 管理员可以审核所有预约

---

### 8. 检查时间冲突

**接口**: `GET /api/reservations/conflict`

**权限**: 需要JWT认证

**查询参数**:
- `labId`: 实验室ID（必填）
- `startTime`: 开始时间（必填，ISO格式）
- `endTime`: 结束时间（必填，ISO格式）
- `excludeId`: 排除的预约ID（可选，用于修改预约时排除自己）

**示例**: `GET /api/reservations/conflict?labId=1&startTime=2024-01-01T08:00:00&endTime=2024-01-01T10:00:00&excludeId=1`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": true
}
```

**说明**: `true`表示有冲突，`false`表示无冲突

---

### 9. 获取实验室预约日历数据

**接口**: `GET /api/reservations/calendar`

**权限**: 需要JWT认证

**查询参数**:
- `labId`: 实验室ID（必填）
- `month`: 月份（必填，格式：YYYY-MM）

**示例**: `GET /api/reservations/calendar?labId=1&month=2024-01`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "startTime": "2024-01-01T08:00:00",
      "endTime": "2024-01-01T10:00:00",
      "status": 1,
      "userName": "张三",
      "labName": "计算机实验室A",
      "purpose": "课程实验",
      "title": "张三 - 课程实验"
    }
  ]
}
```

---

## 状态说明

| 状态值 | 说明 |
|--------|------|
| 0 | 待审核 |
| 1 | 已通过 |
| 2 | 已拒绝 |
| 3 | 已取消 |

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| `LAB_NOT_FOUND` | 实验室不存在 |
| `LAB_CLOSED` | 实验室已关闭 |
| `INVALID_TIME` | 时间参数无效 |
| `TIME_CONFLICT` | 时间冲突 |
| `OUT_OF_HOURS` | 预约时间不在开放时间内 |
| `RESERVATION_NOT_FOUND` | 预约不存在 |
| `RESERVATION_STARTED` | 预约已开始 |
| `RESERVATION_ALREADY_PROCESSED` | 预约已处理 |
| `PERMISSION_DENIED` | 权限不足 |
| `USER_NOT_FOUND` | 用户不存在 |

## 业务规则

1. **创建预约**:
   - 检查实验室状态（必须开放）
   - 检查时间有效性（开始时间不能早于当前时间，结束时间必须晚于开始时间）
   - 检查时间冲突（排除已通过的预约）
   - 检查是否在开放时间内
   - 创建后状态为"待审核"

2. **修改预约**:
   - 只能修改未开始的预约
   - 只能修改自己的预约
   - 修改后需要重新审核（状态变为"待审核"）

3. **取消预约**:
   - 只能取消未开始的预约
   - 只能取消自己的预约

4. **审核预约**:
   - 教师只能审核自己管理的实验室的预约
   - 管理员可以审核所有预约
   - 审批通过时检查时间冲突
   - 已处理的预约不能重复审核

5. **时间冲突检查**:
   - 只检查状态为"已通过"的预约
   - 支持排除指定预约ID（用于修改预约时）

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带JWT Token
2. 时间格式使用ISO 8601格式（`yyyy-MM-ddTHH:mm:ss`）
3. 日期格式使用ISO格式（`yyyy-MM-dd`）
4. 月份格式使用`yyyy-MM`格式
5. 所有接口都进行了参数校验，使用`@Valid`注解
6. 权限控制使用`@PreAuthorize`注解

