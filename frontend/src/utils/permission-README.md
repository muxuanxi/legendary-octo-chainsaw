# 权限控制使用指南

## 概述

本项目实现了完整的权限控制系统，包括：
- 权限验证工具函数
- 角色检查函数
- 动态路由权限过滤
- 路由守卫（登录验证、权限验证）
- 权限状态管理
- 权限指令（v-permission、v-role）

## 权限定义

### 角色类型
- `STUDENT` - 学生
- `TEACHER` - 教师
- `ADMIN` - 管理员

### 权限类型
- `view:laboratory` - 查看实验室
- `create:reservation` - 创建预约
- `view:reservation` - 查看预约
- `borrow:equipment` - 借用设备
- `approve:reservation` - 审核预约
- `manage:laboratory` - 管理实验室
- `manage:user` - 用户管理
- `manage:equipment` - 设备管理
- `view:statistics` - 查看统计
- `export:report` - 导出报表

## 使用方法

### 1. 在组件中使用权限工具函数

```typescript
import { hasPermission, hasRole } from '@/utils/permission'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 检查权限
if (hasPermission(authStore.userRole, 'manage:user')) {
  // 有权限的操作
}

// 检查角色
if (hasRole(authStore.userRole, 'ADMIN')) {
  // 管理员操作
}
```

### 2. 在模板中使用权限指令

```vue
<template>
  <!-- 根据权限显示/隐藏 -->
  <el-button v-permission="'manage:user'">用户管理</el-button>
  
  <!-- 根据角色显示/隐藏 -->
  <el-button v-role="'ADMIN'">管理员功能</el-button>
  
  <!-- 多个权限（需要全部满足） -->
  <el-button v-permission="['manage:user', 'manage:equipment']">
    高级管理
  </el-button>
  
  <!-- 多个角色（任一满足） -->
  <el-button v-role="['TEACHER', 'ADMIN']">
    审批功能
  </el-button>
  
  <!-- 对象形式（支持and/or模式） -->
  <el-button v-permission="{ permission: 'manage:user', mode: 'and' }">
    用户管理
  </el-button>
</template>
```

### 3. 在路由配置中使用权限

```typescript
{
  path: '/users',
  name: 'UserManage',
  component: () => import('@/views/UserManage.vue'),
  meta: {
    title: '用户管理',
    requiresRole: 'ADMIN', // 需要管理员角色
    // 或使用权限
    // requiresPermission: 'manage:user'
  }
}
```

### 4. 使用认证状态管理

```typescript
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 检查是否登录
if (authStore.isLoggedIn) {
  // 已登录
}

// 获取用户角色
const role = authStore.userRole

// 检查权限
if (authStore.hasPermission('manage:user')) {
  // 有权限
}

// 检查角色
if (authStore.hasRole('ADMIN')) {
  // 是管理员
}

// 登录
authStore.login(token, userInfo)

// 登出
authStore.logout()
```

### 5. 使用权限状态管理

```typescript
import { usePermissionStore } from '@/stores/permission'

const permissionStore = usePermissionStore()

// 初始化权限
permissionStore.initPermissions(userRole, allRoutes)

// 检查权限
if (permissionStore.checkPermission('manage:user')) {
  // 有权限
}

// 检查角色
if (permissionStore.checkRole('ADMIN')) {
  // 是管理员
}
```

## 角色权限矩阵

| 功能 | 学生 | 教师 | 管理员 |
|------|------|------|--------|
| 查看实验室 | ✅ | ✅ | ✅ |
| 创建预约 | ✅ | ✅ | ✅ |
| 查看个人预约 | ✅ | ✅ | ✅ |
| 借用设备 | ✅ | ✅ | ✅ |
| 审核预约 | ❌ | ✅ | ✅ |
| 管理实验室 | ❌ | ✅* | ✅ |
| 用户管理 | ❌ | ❌ | ✅ |
| 设备管理 | ❌ | ❌ | ✅ |
| 查看统计 | ✅ | ✅ | ✅ |
| 导出报表 | ❌ | ❌ | ✅ |

*教师只能管理自己负责的实验室

## 注意事项

1. 路由守卫会自动检查权限，无需手动验证
2. 权限指令会自动响应权限变化
3. 建议统一使用 `useAuthStore` 而不是 `useUserStore`
4. 权限检查是实时的，会根据当前用户角色动态判断

