# LaboratoryController API 文档

## 概述

LaboratoryController 提供了实验室相关的所有RESTful API接口，包括实验室的增删改查、可用性查询、预约时间表查询和统计等功能。

## 接口列表

### 1. 添加实验室（管理员）

**接口**: `POST /api/laboratories`

**权限**: 需要ADMIN角色

**请求体**:
```json
{
  "labName": "string (必填, 最大100字符)",
  "labNumber": "string (必填, 最大50字符, 唯一)",
  "capacity": "integer (必填, 最小1)",
  "location": "string (可选, 最大255字符)",
  "openTime": "HH:mm (可选)",
  "closeTime": "HH:mm (可选)",
  "equipmentInfo": "string (可选, JSON格式)",
  "description": "string (可选)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "添加成功",
  "data": {
    "id": 1,
    "labName": "计算机实验室A",
    "labNumber": "LAB001",
    "capacity": 50,
    "location": "教学楼A座301",
    "openTime": "08:00",
    "closeTime": "22:00",
    "equipmentInfo": "{\"computers\": 50}",
    "status": 1,
    "adminName": null,
    "adminId": null,
    "description": "配备50台高性能计算机",
    "availableTime": "08:00 - 22:00"
  }
}
```

**错误响应**:
- `LAB_NUMBER_EXISTS`: 实验室编号已存在

---

### 2. 修改实验室信息（管理员）

**接口**: `PUT /api/laboratories/{id}`

**权限**: 需要ADMIN角色

**路径参数**:
- `id`: 实验室ID

**请求体**:
```json
{
  "labName": "string (可选)",
  "capacity": "integer (可选, 最小1)",
  "location": "string (可选)",
  "openTime": "HH:mm (可选)",
  "closeTime": "HH:mm (可选)",
  "equipmentInfo": "string (可选)",
  "status": "integer (可选, 0-关闭, 1-开放)",
  "description": "string (可选)"
}
```

**响应**:
```json
{
  "success": true,
  "message": "修改成功",
  "data": { ... }
}
```

---

### 3. 删除实验室（管理员，软删除）

**接口**: `DELETE /api/laboratories/{id}`

**权限**: 需要ADMIN角色

**路径参数**:
- `id`: 实验室ID

**响应**:
```json
{
  "success": true,
  "message": "删除成功",
  "data": "删除成功"
}
```

---

### 4. 获取实验室详情

**接口**: `GET /api/laboratories/{id}`

**权限**: 需要JWT认证

**路径参数**:
- `id`: 实验室ID

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "labName": "计算机实验室A",
    "labNumber": "LAB001",
    "capacity": 50,
    "location": "教学楼A座301",
    "openTime": "08:00",
    "closeTime": "22:00",
    "equipmentInfo": "{\"computers\": 50}",
    "status": 1,
    "adminName": "管理员",
    "adminId": 1,
    "description": "配备50台高性能计算机",
    "availableTime": "08:00 - 22:00"
  }
}
```

---

### 5. 分页查询实验室列表

**接口**: `GET /api/laboratories`

**权限**: 需要JWT认证

**查询参数**:
- `page`: 页码（默认0）
- `size`: 每页大小（默认10）
- `labName`: 实验室名称（模糊查询，可选）
- `location`: 位置（模糊查询，可选）
- `status`: 状态（0-关闭，1-开放，可选）

**示例**: `GET /api/laboratories?page=0&size=10&labName=计算机&status=1`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "labName": "计算机实验室A",
        "labNumber": "LAB001",
        "capacity": 50,
        "location": "教学楼A座301",
        "openTime": "08:00",
        "closeTime": "22:00",
        "status": 1,
        "availableTime": "08:00 - 22:00"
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

### 6. 查询可用实验室

**接口**: `GET /api/laboratories/available`

**权限**: 需要JWT认证

**查询参数**:
- `startTime`: 开始时间（必填，ISO格式：2024-01-01T08:00:00）
- `endTime`: 结束时间（必填，ISO格式：2024-01-01T10:00:00）
- `capacity`: 容量要求（可选，最小容量）

**示例**: `GET /api/laboratories/available?startTime=2024-01-01T08:00:00&endTime=2024-01-01T10:00:00&capacity=30`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "labName": "计算机实验室A",
      "labNumber": "LAB001",
      "capacity": 50,
      "location": "教学楼A座301",
      "status": 1,
      "availableTime": "08:00 - 22:00"
    }
  ]
}
```

**说明**: 返回指定时间段内可用且容量满足要求的实验室列表（排除已有预约的实验室）

---

### 7. 获取实验室预约时间表

**接口**: `GET /api/laboratories/{id}/schedule`

**权限**: 需要JWT认证

**路径参数**:
- `id`: 实验室ID

**查询参数**:
- `date`: 日期（必填，ISO格式：2024-01-01）

**示例**: `GET /api/laboratories/1/schedule?date=2024-01-01`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": [
    {
      "startTime": "2024-01-01T08:00:00",
      "endTime": "2024-01-01T10:00:00",
      "status": 1,
      "userName": "张三",
      "purpose": "课程实验"
    },
    {
      "startTime": "2024-01-01T14:00:00",
      "endTime": "2024-01-01T16:00:00",
      "status": 1,
      "userName": "李四",
      "purpose": "项目开发"
    }
  ]
}
```

**状态说明**:
- `0`: 待审核
- `1`: 已通过
- `2`: 已拒绝
- `3`: 已取消

---

### 8. 实验室使用统计（管理员）

**接口**: `GET /api/laboratories/statistics`

**权限**: 需要ADMIN角色

**查询参数**:
- `startDate`: 开始日期（必填，ISO格式：2024-01-01）
- `endDate`: 结束日期（必填，ISO格式：2024-01-31）

**示例**: `GET /api/laboratories/statistics?startDate=2024-01-01&endDate=2024-01-31`

**响应**:
```json
{
  "success": true,
  "message": "操作成功",
  "data": [
    {
      "labId": 1,
      "labName": "计算机实验室A",
      "labNumber": "LAB001",
      "totalReservations": 50,
      "totalHours": 200,
      "usageRate": 80.65
    },
    {
      "labId": 2,
      "labName": "物理实验室B",
      "labNumber": "LAB002",
      "totalReservations": 30,
      "totalHours": 120,
      "usageRate": 48.39
    }
  ]
}
```

**说明**:
- `totalReservations`: 总预约次数（仅统计已通过的预约）
- `totalHours`: 总使用时长（小时）
- `usageRate`: 使用率（百分比，基于每天8小时计算）

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| `LAB_NUMBER_EXISTS` | 实验室编号已存在 |
| `LAB_NOT_FOUND` | 实验室不存在 |
| `INVALID_TIME` | 时间参数无效（开始时间晚于结束时间） |

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带JWT Token
2. 管理员权限的接口需要用户角色为`ADMIN`
3. 删除操作为软删除，不会真正删除数据
4. 所有接口都进行了参数校验，使用`@Valid`注解
5. 时间格式：使用ISO 8601格式（`yyyy-MM-ddTHH:mm:ss` 或 `yyyy-MM-dd`）
6. 可用实验室查询会排除已有预约冲突的实验室
7. 统计功能仅统计状态为"已通过"的预约记录

