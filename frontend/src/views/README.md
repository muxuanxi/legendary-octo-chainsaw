# Vue组件说明

## 已创建的组件

### 1. Login.vue - 用户登录页面

**功能特性**:
- ✅ 用户名和密码登录
- ✅ 记住密码功能（使用localStorage）
- ✅ 忘记密码链接
- ✅ 表单验证
- ✅ 登录成功后跳转到首页
- ✅ 注册链接

**路由**: `/login`

**使用方式**:
```vue
<router-link to="/login">登录</router-link>
```

---

### 2. Register.vue - 用户注册页面

**功能特性**:
- ✅ 完整的注册表单（用户名、密码、确认密码、真实姓名、学号/工号、邮箱、电话、角色）
- ✅ 实时表单验证
- ✅ 密码强度检查（弱/中/强）
- ✅ 密码强度进度条显示
- ✅ 手机号和邮箱格式验证
- ✅ 注册成功后跳转到登录页

**路由**: `/register`

**使用方式**:
```vue
<router-link to="/register">注册</router-link>
```

---

### 3. UserProfile.vue - 个人中心页面

**功能特性**:
- ✅ 使用Tab组件分页显示（个人信息、修改密码）
- ✅ 个人信息展示和编辑
- ✅ 修改密码功能
- ✅ 原密码验证
- ✅ 表单验证

**路由**: `/profile`

**权限**: 需要登录

**使用方式**:
```vue
<router-link to="/profile">个人中心</router-link>
```

---

### 4. UserManage.vue - 用户管理页面

**功能特性**:
- ✅ 用户列表表格（Element Plus Table组件）
- ✅ 搜索功能（按用户名、角色、状态搜索）
- ✅ 操作按钮（编辑、禁用/启用、删除）
- ✅ 分页组件
- ✅ 添加用户按钮（打开弹窗）
- ✅ 状态标签显示
- ✅ 角色标签显示

**路由**: `/users`

**权限**: 需要ADMIN角色

**使用方式**:
```vue
<router-link to="/users">用户管理</router-link>
```

---

## TypeScript类型定义

### types/user.ts

定义了以下类型：
- `User` - 用户信息
- `UserProfileDTO` - 用户信息DTO
- `LoginData` - 登录数据
- `LoginResponse` - 登录响应
- `RegisterData` - 注册数据
- `UserUpdateData` - 用户更新数据
- `PasswordUpdateData` - 密码更新数据
- `UserQueryParams` - 用户查询参数
- `PageResult<T>` - 分页结果
- `RoleOption` - 角色选项

---

## API接口

### api/user.ts

提供了完整的用户相关API：
- `register()` - 用户注册
- `login()` - 用户登录
- `getProfile()` - 获取当前用户信息
- `updateProfile()` - 更新个人信息
- `updatePassword()` - 修改密码
- `getUserById()` - 根据ID查询用户
- `getUserList()` - 分页查询用户列表
- `updateUserStatus()` - 修改用户状态
- `deleteUser()` - 删除用户

---

## 路由配置

所有组件已添加到路由配置中：

```typescript
{
  path: '/login',
  name: 'Login',
  component: () => import('@/views/Login.vue'),
  meta: { title: '登录', requiresAuth: false }
},
{
  path: '/register',
  name: 'Register',
  component: () => import('@/views/Register.vue'),
  meta: { title: '注册', requiresAuth: false }
},
{
  path: '/profile',
  name: 'UserProfile',
  component: () => import('@/views/UserProfile.vue'),
  meta: { title: '个人中心' }
},
{
  path: '/users',
  name: 'UserManage',
  component: () => import('@/views/UserManage.vue'),
  meta: { title: '用户管理', requiresRole: 'ADMIN' }
}
```

---

## 使用注意事项

1. **登录状态**: Login.vue和Register.vue不需要登录，其他页面需要
2. **权限控制**: UserManage.vue需要ADMIN角色权限
3. **表单验证**: 所有表单都使用了Element Plus的验证规则
4. **错误处理**: 所有API调用都包含了错误处理
5. **用户体验**: 所有操作都有loading状态和成功/失败提示

---

## 样式说明

所有组件都使用了：
- Element Plus组件库
- SCSS样式
- 响应式设计
- 统一的UI风格

